package ru.iliya.hotelbackoffice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hotelBackofficeOpenAPI() {
        Info info = new Info()
                .title("Hotel Backoffice API")
                .version("v1")
                .description("""
                        REST API бэк-офиса туроператора для просмотра и редактирования карточек отелей.
                        HTML-интерфейс доступен по маршрутам / и /api/v1/hotel/{id}, а JSON-операции —
                        по маршрутам /api/v1/hotels и /api/v1/hotel/{id}.
                        """);

        return new OpenAPI().info(info);
    }
}
