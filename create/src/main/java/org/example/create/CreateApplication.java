package org.example.create;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.example")
public class CreateApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreateApplication.class, args);
    }
}