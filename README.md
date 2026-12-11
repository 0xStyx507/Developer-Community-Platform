# Developer Community Platform

Plataforma full-stack para construir una comunidad de desarrolladores alrededor de publicaciones, respuestas, etiquetas y colaboración técnica.

El proyecto está diseñado como una base evolutiva para una plataforma de comunidad: backend seguro, frontend web, persistencia versionada, desarrollo reproducible con Docker y una arquitectura preparada para crecer sin mezclar responsabilidades.

## El flujo en 60 segundos

1. Crea una cuenta y abre **Mi espacio**.
2. Publica una pregunta con una o dos etiquetas.
3. En otro perfil del navegador, crea una segunda cuenta. Abre la publicación
   desde **Explorar** y envía una respuesta.
4. Abre el hilo como visitante para confirmar que la respuesta quedó guardada.

![Vista del hilo con una pregunta sobre Flyway, etiquetas y una respuesta de ejemplo.](docs/images/hilo-publicacion.jpg)

Captura del hilo como visitante en un entorno de prueba con cuentas y contenido
ficticios. El flujo también se valida en Chromium con Spring Boot y PostgreSQL.

### Demo interactiva de portafolio

[Abre la demo pública](https://dev-community-demo-0xstyx507.famouswallaby5.chatgpt.site). No necesitas registrarte.

La carpeta [`demo/`](demo/) es una versión estática con datos ficticios.
Permite buscar, simular el rol de autor para publicar y cambiar al rol de
participante para responder. No pide credenciales ni conecta con la API:
los cambios se descartan al recargar o pulsar **Reiniciar demo**.
La prueba en Chromium valida el flujo en móvil, sin llamadas externas.

### Laboratorio CloudOps sin AWS

[Ejecuta el laboratorio DEV](docs/CLOUDOPS-LAB.md) para comprobar el arranque de
la app, un fallo controlado, el rollback, la continuidad de un registro y el
readback de marcadores en Floci (CloudWatch Logs emulado).

## Estado del proyecto

La plataforma se encuentra en evolución activa. La base actual incluye autenticación, gestión de sesiones, publicaciones, etiquetas, respuestas, perfil de usuario, auditoría, documentación OpenAPI y un frontend inicial en Next.js.

## Capacidades actuales

- Registro, inicio de sesión, renovación y cierre de sesión.
- Tokens de acceso JWT y refresh token mediante cookie `HttpOnly`.
- Contraseñas protegidas con BCrypt.
- Consulta pública de publicaciones con búsqueda y filtro por etiqueta.
- Creación, actualización y archivado de publicaciones.
- Gestión de respuestas asociadas a publicaciones.
- Etiquetas reutilizables y normalizadas.
- Perfil del usuario autenticado.
- Validación de entrada con Jakarta Bean Validation.
- Manejo uniforme de errores HTTP.
- Auditoría de eventos relevantes de autenticación y contenido.
- Migraciones de base de datos administradas con Flyway.
- Health checks para operación DEV.
- Interfaz web con Next.js, React y TypeScript.

## Arquitectura

El backend sigue una variante pragmática de Clean Architecture, con separación explícita entre dominio, casos de uso, adaptadores y configuración técnica.

```text
com.community.platform
├── domain/model
│   ├── user
│   ├── auth
│   ├── post
│   └── audit
├── application
│   ├── dto
│   ├── service
│   └── strategy
├── adapters
│   ├── in/web
│   └── out/persistence
└── infrastructure
    ├── config
    └── security
```

Patrones principales:

- **Repository:** persistencia encapsulada en repositorios JPA.
- **Service:** casos de uso y coordinación de reglas de aplicación.
- **DTO:** contratos de entrada y salida independientes de la exposición de entidades.
- **Strategy:** políticas reemplazables, como la autorización para modificar publicaciones.

Regla de dependencia: los controladores no contienen lógica de negocio; los servicios coordinan los casos de uso; la infraestructura concentra la configuración de Spring y seguridad; y los adaptadores traducen HTTP y persistencia.

## Stack tecnológico

### Backend

- Java 21
- Spring Boot 3.3.5
- Spring Web
- Spring Security
- Spring Data JPA
- PostgreSQL 16
- Flyway
- JWT con `java-jwt`
- Jakarta Bean Validation
- Springdoc OpenAPI
- Lombok para reducir código repetitivo en entidades y componentes Spring
- Maven

### Frontend

- Next.js 14
- React 18
- TypeScript 5
- Node.js 22 para CI

### DevOps y calidad

- Docker y Docker Compose
- GitHub Actions
- PostgreSQL como servicio de desarrollo y CI
- Health endpoint de Spring Actuator

## Requisitos

Para ejecutar el proyecto con Docker:

- Docker Desktop con Docker Compose.
- Git.

Para ejecutar servicios directamente en el host:

- JDK 21.
- Maven 3.9 o superior.
- Node.js 22 y npm.
- PostgreSQL 16, si el backend no se ejecuta mediante Docker Compose.

## Inicio rápido con Docker Compose

Desde la raíz del repositorio, comprueba que tengas Docker iniciado y
`docker compose version` disponible. Compose usa los puertos locales `3000`,
`8080` y `5432`; déjalos libres antes de arrancar.

Si ya tienes `.env`, conserva tu archivo. Si no, crea uno a partir de la plantilla:

**Linux o macOS:**

```bash
cp .env.example .env
```

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Antes de arrancar, sustituye
`JWT_SECRET` por un valor aleatorio de al menos 32 caracteres. No uses
credenciales de producción ni subas `.env` al repositorio.

```bash
docker compose config --quiet
docker compose up --build --detach
docker compose ps
```

- Abre [Dev Community](http://localhost:3000) para probar el flujo.
- Comprueba el [estado de la API](http://localhost:8080/actuator/health): debe
  devolver `"status":"UP"`.
- Para explorar el contrato, abre [Swagger UI](http://localhost:8080/swagger-ui/index.html)
  o descarga [OpenAPI YAML](http://localhost:8080/openapi.yaml).

El primer build tarda más porque descarga imágenes y dependencias. Si la API
aún no responde, revisa `docker compose logs --tail=80 backend frontend`.

`docker compose down` detiene el entorno y conserva los datos locales.
`docker compose down --volumes` también borra el volumen de PostgreSQL:
úsalo solo cuando quieras reiniciar un entorno desechable.

## Variables de entorno

Las variables de desarrollo están documentadas en `.env.example`.

| Variable | Uso | Valor local sugerido |
| --- | --- | --- |
| `POSTGRES_DB` | Nombre de la base de datos | `developer_community` |
| `POSTGRES_USER` | Usuario de PostgreSQL | `developer_community` |
| `POSTGRES_PASSWORD` | Contraseña local de PostgreSQL | Cambiar fuera de local |
| `DB_URL` | URL JDBC del backend | `jdbc:postgresql://localhost:5432/developer_community` |
| `DB_USERNAME` | Usuario JDBC | Igual a `POSTGRES_USER` |
| `DB_PASSWORD` | Contraseña JDBC | Igual a `POSTGRES_PASSWORD` |
| `JWT_SECRET` | Firma de tokens JWT | Secreto aleatorio de 32+ caracteres |
| `JWT_ISSUER` | Emisor de tokens | `developer-community-platform` |
| `JWT_ACCESS_TOKEN_TTL_SECONDS` | Duración del access token | `900` |
| `JWT_REFRESH_TOKEN_TTL_SECONDS` | Duración del refresh token | `604800` |
| `REFRESH_COOKIE_SECURE` | Requiere HTTPS para la cookie | `false` en local |
| `FRONTEND_URL` | Origen permitido por CORS | `http://localhost:3000` |
| `NEXT_PUBLIC_API_URL` | URL base consumida por Next.js | `http://localhost:8080/api/v1` |

No subas `.env` ni secretos reales al repositorio. `.env.example` solo contiene valores de referencia para desarrollo.

## API principal

La especificación completa y ejecutable está disponible en Swagger UI.

El contrato versionado se mantiene en [`docs/openapi.yaml`](docs/openapi.yaml) y se publica en `/openapi.yaml` para que Swagger UI lo consuma directamente.

### Autenticación

| Método | Endpoint | Descripción |
| --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Registra un usuario y crea una sesión |
| `POST` | `/api/v1/auth/login` | Autentica un usuario |
| `POST` | `/api/v1/auth/refresh` | Renueva el access token usando la cookie de refresh |
| `DELETE` | `/api/v1/auth/logout` | Revoca la sesión actual |

### Publicaciones y respuestas

| Método | Endpoint | Descripción |
| --- | --- | --- |
| `GET` | `/api/v1/posts` | Lista publicaciones públicas; admite `query`, `tag` y paginación |
| `GET` | `/api/v1/posts/{id}` | Obtiene una publicación |
| `POST` | `/api/v1/posts` | Crea una publicación autenticada |
| `PUT` | `/api/v1/posts/{id}` | Actualiza una publicación autorizada |
| `DELETE` | `/api/v1/posts/{id}` | Archiva una publicación autorizada |
| `POST` | `/api/v1/posts/{id}/replies` | Agrega una respuesta autenticada |

### Usuario

| Método | Endpoint | Descripción |
| --- | --- | --- |
| `GET` | `/api/v1/users/me` | Obtiene el perfil del usuario autenticado |

## Desarrollo sin Docker

### Backend

Configura PostgreSQL y las variables de entorno requeridas. Después ejecuta desde `developer-community-platform/`:

```bash
mvn test
mvn spring-boot:run
```

### Frontend

Desde `frontend/`:

```bash
npm ci
npm run dev
```

Comandos disponibles:

```bash
npm run lint
npm run test
npm run build
```

`npm run test` ejecuta la comprobación de tipos con TypeScript.

## Pruebas y CI

La pipeline de GitHub Actions ejecuta:

- Backend: pruebas Maven con PostgreSQL 16.
- Frontend: instalación reproducible con `npm ci`, lint, comprobación de tipos y build de producción.

Validaciones recomendadas antes de abrir un pull request:

```bash
docker compose config

cd developer-community-platform
mvn test

cd ../frontend
npm ci
npm run lint
npm run test
npm run build
```

## Seguridad

- No almacenar secretos en código, commits, logs ni respuestas HTTP.
- Usar secretos diferentes para local, CI, DEV y producción.
- Mantener `JWT_SECRET` fuera del repositorio y rotarlo cuando exista exposición.
- Mantener `REFRESH_COOKIE_SECURE=true` en entornos HTTPS.
- Revisar cambios de autenticación, autorización, CORS, migraciones y dependencias antes de desplegar.
- No habilitar logging SQL sensible en entornos compartidos sin una justificación operativa.

## Estructura del repositorio

```text
.
├── developer-community-platform/ # API Spring Boot
│   ├── src/main/java/          # Código Clean Architecture
│   ├── src/main/resources/     # Configuración y migraciones Flyway
│   ├── src/test/               # Pruebas backend
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                   # Aplicación Next.js + TypeScript
├── .github/workflows/ci.yml    # Pipeline de validación
├── .env.example                # Plantilla de configuración local
├── docker-compose.yml          # Stack de desarrollo
├── AGENTS.md                   # Reglas operativas del repositorio
└── README.md
```

## Flujo de contribución

1. Crea una rama descriptiva desde la rama de trabajo vigente.
2. Mantén los cambios enfocados y respeta la arquitectura existente.
3. Añade o actualiza pruebas cuando cambie el comportamiento.
4. Ejecuta las validaciones locales antes de abrir el pull request.
5. Documenta migraciones, cambios de contrato API y variables nuevas.
6. Solicita revisión técnica, de seguridad y de regresión cuando el cambio lo requiera.

## Roadmap técnico

- Completar la evolución del dominio de comunidad.
- Ampliar pruebas unitarias, integración y smoke testing API.
- Consolidar puertos de aplicación para desacoplar casos de uso de Spring Data.
- Mejorar observabilidad, métricas y trazabilidad.
- Preparar despliegue DEV con gestión segura de secretos.
- Ampliar el frontend con flujos completos de publicación, respuestas y moderación.

## Licencia

No se ha definido una licencia pública para este repositorio. El uso y redistribución deben acordarse con los responsables del proyecto.

## Prueba de navegador del sprint

Con el stack local de Docker Compose activo y datos desechables:

```bash
npm --prefix frontend ci
npm --prefix frontend exec -- playwright install chromium
npm --prefix frontend run test:browser
```

La prueba registra dos cuentas ficticias, publica desde la primera, responde
desde la segunda y abre el hilo como visitante para comprobar persistencia y
que el formulario solo se muestra con sesión. GitHub Actions ejecuta el mismo
flujo contra Next.js, Spring Boot y PostgreSQL, sin usar servicios productivos.

## Pruebas de permisos sobre publicaciones

`mvn test` en `developer-community-platform/` cubre la política de edición y
archivado en el servicio: el autor, moderación y administración pueden
gestionar una publicación; otra cuenta con rol de miembro no puede cambiarla.
Los casos de rechazo verifican que no cambien el contenido, las etiquetas ni
el estado, y que no se registre una auditoría de éxito. Estas pruebas usan
entidades ficticias y la política real, sin iniciar HTTP ni PostgreSQL.
