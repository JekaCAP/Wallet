package ru.open.source.wallet;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApiConfig — конфигурация Swagger/OpenAPI для документации REST API.
 * <p>
 * Настраивает информацию о версии, названии и описании API.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wallet API")
                        .version("1.0")
                        .description("API для управления кошельками и транзакциями"));
    }
}
