package com.pharmagest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PharmaGestApplication {

    public static void main(String[] args) {
        SpringApplication.run(PharmaGestApplication.class, args);
    }
}
