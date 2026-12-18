package com.kohatest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "koha.oai")
public record KohaOaiProperties(
        String baseUrl,
        String path,
        String metadataPrefix
) {}