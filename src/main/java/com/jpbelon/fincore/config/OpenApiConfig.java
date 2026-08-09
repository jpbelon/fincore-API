package com.jpbelon.fincore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fincoreOpenAPI() {

        return new OpenAPI()
                .info(
                        new Info()
                                .title("Fincore API")
                                .description(
                                        "REST API for customer, account, "
                                                + "transfer and transaction management."
                                )
                                .version("1.0.0")
                );
    }
}