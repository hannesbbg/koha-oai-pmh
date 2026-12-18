package com.kohatest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KohaTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(KohaTestApplication.class, args);
    }
}