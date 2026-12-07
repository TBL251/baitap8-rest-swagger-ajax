package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BaiTap 8 - Spring Boot 3 RESTful API")
                        .version("1.0")
                        .description("Swagger 3 / OpenAPI 3 documentation for Category and Product CRUD APIs"));
    }
}
