package com.toukrichte.doitapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DoItApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoItApiApplication.class, args);
    }

}

