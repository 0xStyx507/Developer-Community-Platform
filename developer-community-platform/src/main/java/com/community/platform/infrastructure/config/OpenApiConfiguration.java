package com.community.platform.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/** Provides the base metadata and bearer scheme for the generated OpenAPI fallback. */
public class OpenApiConfiguration {

    @Bean
    OpenAPI developerCommunityOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Developer Community Platform API")
                        .version("v1")
                        .description("API para publicaciones, respuestas, etiquetas y moderación."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
