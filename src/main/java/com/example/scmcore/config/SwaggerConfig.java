package com.example.scmcore.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI scmCoreOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("SCM Core API (SAP MM Style)")
                .description("문서 중심 설계 - POST 기반 재고 관리")
                .version("1.0.0"));
    }
}
