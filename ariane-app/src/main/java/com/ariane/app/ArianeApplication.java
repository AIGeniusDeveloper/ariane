package com.ariane.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.ariane")
public class ArianeApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArianeApplication.class, args);
    }
}
