package com.mrpd.server.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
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
public class SwaggerConfig {

    /**
     * OpenAPI 설정을 커스터마이징합니다.
     * 문서 정보와 JWT Bearer 토큰 인증 방식을 한곳에서 설정합니다.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        Info info = new Info()
                .title("MYKOT API 문서")
                .version("v1.0.0")
                .description("MYKOT 프로젝트의 백엔드 API 명세서입니다.");

        String securitySchemeName = "bearerAuth";
        SecurityScheme bearerAuthScheme = new SecurityScheme()
                .name(securitySchemeName)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER);

        SecurityRequirement securityRequirement = new SecurityRequirement().addList(securitySchemeName);

        return new OpenAPI()
                .info(info)
                .addSecurityItem(securityRequirement)
                .components(new Components().addSecuritySchemes(securitySchemeName, bearerAuthScheme));
    }

    /**
     * API v1 그룹 설정
     * /api/v1/** 경로의 API만 따로 모아서 볼 수 있게 합니다.
     */
    @Bean
    public GroupedOpenApi groupApiV1() {
        return GroupedOpenApi.builder()
                .group("apiV1")
                .pathsToMatch("/api/v1/**")
                .build();
    }

    /**
     * 기본 컨트롤러 그룹 설정
     * /api/** 경로를 제외한 나머지 컨트롤러들을 묶습니다.
     */
    @Bean
    public GroupedOpenApi groupController() {
        return GroupedOpenApi.builder()
                .group("controller")
                .pathsToExclude("/api/**")
                .build();
    }
}