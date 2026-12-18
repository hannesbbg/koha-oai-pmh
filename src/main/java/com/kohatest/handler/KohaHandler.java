package com.kohatest.handler;

import com.kohatest.dto.MarcRecordDto;
import com.kohatest.oai.KohaOaiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class KohaHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(KohaHandler.class);

    private final KohaOaiClient kohaOaiClient;

    public KohaHandler(KohaOaiClient kohaOaiClient) {
        this.kohaOaiClient = kohaOaiClient;
    }

    public MarcRecordDto getMarcRecord(String oaiIdentifier) {
        return kohaOaiClient.fetchMarcRecord(oaiIdentifier);
    }
}