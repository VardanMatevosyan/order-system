package com.example.ordering;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableJpaRepositories(basePackages = "com.example.ordering.repository")
@EntityScan(basePackages = "com.example.ordering.model.entity")
@EnableJpaAuditing
@EnableScheduling
@SpringBootApplication
public class OrderingSmApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderingSmApplication.class, args);
    }

}
