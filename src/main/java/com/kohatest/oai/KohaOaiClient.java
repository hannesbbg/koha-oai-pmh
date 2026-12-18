package com.kohatest.oai;

import com.kohatest.config.KohaOaiProperties;
import com.kohatest.dto.MarcRecordDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class KohaOaiClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(KohaOaiClient.class);

    private final RestClient restClient;
    private final KohaMarcXmlParser parser;
    private final KohaOaiProperties properties;

    public KohaOaiClient(KohaOaiProperties properties, KohaMarcXmlParser parser) {
        this.properties = properties;
        this.restClient = RestClient.builder().baseUrl(properties.baseUrl()).build();
        this.parser = parser;
    }

    public String fetchRawGetRecordXml(String identifier) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(properties.path())
                        .queryParam("verb", "GetRecord")
                        .queryParam("identifier", identifier)
                        .queryParam("metadataPrefix", properties.metadataPrefix())
                        .build())
                .retrieve()
                .body(String.class);
    }

    public MarcRecordDto fetchMarcRecord(String identifier) {
        String xml = fetchRawGetRecordXml(identifier);

        return parser.parse(xml);
    }
}