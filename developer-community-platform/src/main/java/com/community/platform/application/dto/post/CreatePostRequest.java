package com.community.platform.application.dto.post;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreatePostRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 20_000) String content,
        @NotEmpty @Size(max = 10) Set<@Valid @NotBlank @Size(max = 50) String> tags
) {
}
