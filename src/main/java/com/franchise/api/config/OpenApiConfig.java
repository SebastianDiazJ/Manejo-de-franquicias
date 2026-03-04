package com.franchise.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Manejo de Franquicias API")
                        .version("1.0.0")
                        .description("API REST reactiva para gestión de franquicias, "
                                + "sucursales y productos.")
                        .contact(new Contact()
                                .name("Sebastián Díaz CONTACTAME:")
                                .email("sebasdj2006@gmail.com")));
    }
}
