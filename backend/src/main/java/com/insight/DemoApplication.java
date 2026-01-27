package com.insight;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration.class
})
@Slf4j
public class DemoApplication {

    public static void main(String[] args) {
        log.info("Application is starting...");
        SpringApplication.run(DemoApplication.class, args);
        log.info("Application started successfully!");
    }

}
