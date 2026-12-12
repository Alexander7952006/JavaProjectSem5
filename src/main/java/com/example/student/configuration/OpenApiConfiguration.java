package com.example.student.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    private static final String BEARER_AUTH = "bearerAuth";

    @Bean //@Bean говорит Spring, что результат выполнения этого метода нужно зарегистрировать как Bean в Spring-контейнере
    public OpenAPI studentOpenApi() {
        return new OpenAPI()
                .info(new Info() // Здесь задаётся информация, которую пользователь увидит в Swagger
                        .title("Student API") // название API
                        .description("Управление студентами и пользователями")
                        .version("1.0"))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH)) // Эта часть добавляет требование безопасности в документацию OpenAPI
                .components(new Components() // Добавляет компоненты OpenAPI
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme() // Регистрирует схему безопасности
                                .type(SecurityScheme.Type.HTTP) // Используется HTTP-авторизация
                                .scheme("bearer") // 	Используется схема Bearer
                                .bearerFormat("JWT"))); // 	Указывается формат токена JWT
    }
}
