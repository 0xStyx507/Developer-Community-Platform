#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.."
for command in docker git openssl jq timeout; do
  command -v "$command" >/dev/null || { echo "Missing dependency: $command" >&2; exit 1; }
done
docker compose version >/dev/null

project="dcp-floci-$(openssl rand -hex 8)"
good="$project:good"
candidate="$project:candidate"
frontend="$project:frontend"
export DCP_LAB_BACKEND_IMAGE="$good" DCP_LAB_FRONTEND_IMAGE="$frontend" DCP_LAB_SERVER_PORT=8080
export DCP_LAB_DB_PASSWORD="$(openssl rand -hex 24)" DCP_LAB_JWT_SECRET="$(openssl rand -hex 32)"

compose() {
  docker compose --env-file /dev/null --project-name "$project" -f labs/floci-rollback/compose.yml "$@"
}

cleanup() {
  local code=$? image
  trap - EXIT
  compose down --volumes --remove-orphans --timeout 10 || code=1
  for image in "$frontend" "$candidate" "$good"; do
    if docker image inspect "$image" >/dev/null 2>&1; then
      docker image rm "$image" >/dev/null || code=1
    fi
  done
  exit "$code"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

# Refuse host exposure, Docker socket mounts, and host networking before starting services.
compose config --format json | jq -e '
  .networks.default.internal == true
  and all(.services[];
    ((.ports // []) | length == 0)
    and (.privileged != true)
    and (.network_mode // "" | . != "host")
    and all((.volumes // [])[]; .type == "volume")
  )
' >/dev/null

compose pull postgres floci
# Only build committed sources: do not upload local env files or ignored data to the daemon.
git archive HEAD:developer-community-platform |
  docker build --label org.community.lab=known-good --tag "$good" -
git archive HEAD:developer-community-platform |
  docker build --label org.community.lab=candidate --tag "$candidate" -
git archive HEAD:frontend |
  docker build --build-arg NEXT_PUBLIC_API_URL=http://backend:8080/api/v1 --tag "$frontend" -
good_id="$(docker image inspect --format '{{.Id}}' "$good")"
candidate_id="$(docker image inspect --format '{{.Id}}' "$candidate")"
[[ "$good_id" != "$candidate_id" ]]

probe() {
  compose exec -T frontend node --input-type=module - "$@" < labs/floci-rollback/probe.mjs
}

wait_ready() {
  local deadline=$((SECONDS + 120)) output
  until output="$(probe ready 2>&1)"; do
    if (( SECONDS >= deadline )); then
      printf 'App readiness timed out: %s\n' "$output" >&2
      return 1
    fi
    sleep 2
  done
}

backend_container() {
  compose ps --all --quiet backend
}

assert_image() {
  [[ "$(docker inspect --format '{{.Image}}' "$(backend_container)")" == "$1" ]]
}

# Send only synthetic phase/image metadata to the local emulator via its AWS JSON protocol.
logs() {
  compose exec -T floci curl -fsS --noproxy '*' --max-time 10 \
    --aws-sigv4 aws:amz:us-east-1:logs --user test:test \
    -H 'Content-Type: application/x-amz-json-1.1' -H "X-Amz-Target: Logs_20140328.$1" \
    --data-binary "$2" http://127.0.0.1:4566/
}

group='/developer-community-platform/lab'
stream_payload="$(jq -cn --arg group "$group" --arg stream "$project" \
  '{logGroupName:$group,logStreamName:$stream}')"
record() {
  local phase="$1" image_id="$2" message payload
  message="$(jq -cn --arg phase "$phase" --arg imageId "$image_id" '{phase:$phase,imageId:$imageId}')"
  payload="$(jq --arg message "$message" --argjson timestamp "$(($(date +%s) * 1000))" \
    '. + {logEvents:[{timestamp:$timestamp,message:$message}]}' <<< "$stream_payload")"
  logs PutLogEvents "$payload" | jq -e '(.rejectedLogEventsInfo // {}) == {}' >/dev/null
}

compose up -d --wait --wait-timeout 150
steady_containers="$(compose ps --quiet postgres frontend floci)"
baseline_container="$(backend_container)"
assert_image "$good_id"
wait_ready
post_id="$(probe seed "$project")"
echo "PASS baseline: Next.js login page, Spring health, password login, and PostgreSQL-backed post; image $good_id"
logs CreateLogGroup "$(jq -cn --arg group "$group" '{logGroupName:$group}')" >/dev/null
logs CreateLogStream "$stream_payload" >/dev/null
record baseline-ready "$good_id"

export DCP_LAB_BACKEND_IMAGE="$candidate" DCP_LAB_SERVER_PORT=invalid-lab-port
compose up -d --no-deps --force-recreate backend
assert_image "$candidate_id"
failed_container="$(backend_container)"
[[ "$failed_container" != "$baseline_container" ]]
[[ "$(timeout 60 docker wait "$failed_container")" == 1 ]]
compose logs --no-color --no-log-prefix backend | grep -F 'Failed to convert from type [java.lang.String] to type [java.lang.Integer] for value [invalid-lab-port]' >/dev/null
if probe ready >/dev/null 2>&1; then
  echo 'Candidate unexpectedly passed readiness' >&2
  exit 1
fi
echo "PASS candidate: expected server.port conversion failure; image $candidate_id"
record candidate-failed "$candidate_id"

export DCP_LAB_BACKEND_IMAGE="$good" DCP_LAB_SERVER_PORT=8080
compose up -d --no-deps --force-recreate backend
assert_image "$good_id"
[[ "$(backend_container)" != "$failed_container" ]]
[[ "$(compose ps --quiet postgres frontend floci)" == "$steady_containers" ]]
wait_ready
probe verify "$project" "$post_id"
echo "PASS rollback: exact baseline image restored; frontend and Spring ready; same PostgreSQL record read back"
record rollback-ready "$good_id"

logs GetLogEvents "$(jq '. + {startFromHead:true}' <<< "$stream_payload")" |
  jq -e --arg good "$good_id" --arg candidate "$candidate_id" '
    (.events | map(.message | fromjson) | sort_by(.phase)) == [
      {phase:"baseline-ready",imageId:$good},
      {phase:"candidate-failed",imageId:$candidate},
      {phase:"rollback-ready",imageId:$good}
    ]' >/dev/null
echo 'PASS Floci CloudWatch Logs: all three phase markers read back'
