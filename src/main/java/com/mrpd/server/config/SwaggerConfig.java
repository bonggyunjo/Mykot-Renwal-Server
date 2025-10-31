package com.mrpd.server.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI 설정 클래스
 * API 문서화를 위한 Swagger UI 설정 및 JWT 인증 설정을 구성합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "MRPD API 문서", version = "v1.0.0", description = "API 설명을 여기에 작성합니다.")
)
public class SwaggerConfig {

    /**
     * OpenAPI 설정을 커스터마이징합니다.
     * JWT Bearer 토큰 인증 방식을 설정합니다.
     *
     * @return 커스터마이징된 OpenAPI 객체
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // JWT Bearer 토큰 인증 스키마 설정
        SecurityScheme bearerAuthScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        // 모든 API에 JWT 인증 요구사항 추가
        SecurityRequirement securityRequirement = new SecurityRequirement().addList("bearerAuth");

        return new OpenAPI()
                .addSecurityItem(securityRequirement)
                .components(new Components().addSecuritySchemes("bearerAuth", bearerAuthScheme));
    }

    /**
     * API v1 그룹을 생성합니다.
     * /api/v1/** 경로의 모든 API를 하나의 그룹으로 묶습니다.
     *
     * @return API v1 그룹 설정
     */
    @Bean
    public GroupedOpenApi groupApiV1() {
        return GroupedOpenApi.builder()
                .group("apiV1")
                .pathsToMatch("/api/v1/**")
                .build();
    }

    /**
     * 컨트롤러 그룹을 생성합니다.
     * /api/** 경로를 제외한 모든 경로를 하나의 그룹으로 묶습니다.
     *
     * @return 컨트롤러 그룹 설정
     */
    @Bean
    public GroupedOpenApi groupController() {
        return GroupedOpenApi.builder()
                .group("controller")
                .pathsToExclude("/api/**")
                .build();
    }
}