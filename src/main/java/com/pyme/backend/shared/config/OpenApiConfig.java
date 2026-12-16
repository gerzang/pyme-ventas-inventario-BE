package com.pyme.backend.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        //  final String securitySchemeName = "bearerAuth";

        return new OpenAPI().info(new Info()
                .title("PYME Ventas e Inventario API")
                .version("v1")
                .description("API REST de inventario, ventas y fidelización para microemprendedores"));
    }
}
