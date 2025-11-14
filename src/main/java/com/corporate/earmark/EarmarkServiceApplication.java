package com.corporate.earmark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class EarmarkServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EarmarkServiceApplication.class, args);
    }
}


