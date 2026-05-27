package com.coupon.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI couponOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Coupon Service API")
                .description("API REST para gestão de cupons — desafio técnico DDD")
                .version("1.0.0")
                .contact(new Contact().name("Coupon Service").email("dev@example.com")));
  }
}
