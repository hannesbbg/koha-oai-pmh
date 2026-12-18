package com.kohatest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CatalogMergeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogMergeApplication.class, args);
    }
}