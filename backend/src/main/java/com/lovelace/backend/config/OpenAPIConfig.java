package com.lovelace.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

  @Bean
  public OpenAPI employeeManagementAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("Employee Management API")
            .version("1.0.0")
            .description("REST API for managing employees"))
        .servers(List.of(
            new Server()
                .url("http://localhost:8080")
                .description("Local Development server")
        ));
  }
}
