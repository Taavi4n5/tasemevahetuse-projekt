package com.example.pricing;

import com.example.core.config.CoreConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(CoreConfiguration.class)
public class PricingApplication {
    static void main(String[] args) {
        SpringApplication.run(PricingApplication.class, args);
    }
}
