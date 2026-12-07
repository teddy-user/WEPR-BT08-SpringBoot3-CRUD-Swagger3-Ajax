package vn.iotstar.config;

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
                        .title("WEPR330479 - Category & Product RESTful API")
                        .version("1.0.0")
                        .description("Spring Boot 3.1.5 CRUD RESTful API cho Category và Product, cấu hình Swagger 3 (OpenAPI 3) và giao diện AJAX.")
                        .contact(new Contact().name("vn.iotstar")));
    }
}
