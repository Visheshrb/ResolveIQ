package com.resolveiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ResolveIqApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResolveIqApplication.class, args);
    }
}
