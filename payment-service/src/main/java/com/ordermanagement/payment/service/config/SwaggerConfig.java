package com.ordermanagement.payment.service.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI paymentServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment Service API")
                        .version("1.0")
                        .description("""
                            This API handles payment operations.

                            Features:
                            - Capture payment for an order
                            - Fetch payment details
                            - Refund payment

                            Business Rules:
                            - One payment per order
                            - Idempotency key prevents duplicate payments
                            - Refund allowed only for captured payments
                            """)
                );
    }

}
