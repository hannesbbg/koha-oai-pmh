package com.kohatest.rest;

import com.kohatest.dto.MarcRecordDto;
import com.kohatest.handler.KohaHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Catalog", description = "OAI-PMH-Aufruf an Koha und transformieren der Daten")
public class CatalogController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogController.class);
    private static final Pattern OAI_ID_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9+.-]*:.+");

    private final KohaHandler kohaHandler;

    public CatalogController(KohaHandler mergeService) {
        this.kohaHandler = mergeService;
    }

    @GetMapping("/record")
    @Operation(
            summary = "Einzelnen Katalogdatensatz laden und transformieren",
            description = "Holt einen MARC21-Record per OAI-PMH (GetRecord) aus Koha und transformiert Felder."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Datensatz erfolgreich geladen",
                    content = @Content(
                            array = @ArraySchema(schema = @Schema(implementation = MarcRecordDto.class))
                    )
            )
    })
    public ResponseEntity<List<MarcRecordDto>> record(
            @Parameter(description = "OAI-PMH-Identifier in Koha", example = "KOHA-OAI-TEST:1", required = true)
            @RequestParam("identifier") List<String> identifier) {
        LOGGER.info("record() with identifier=[{}]", identifier);

        if (identifier == null || identifier.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<MarcRecordDto> result = new ArrayList<>();

        for (String rawId : identifier) {
            String id = rawId == null ? null : rawId.trim();
            if (id == null || id.isEmpty() || !OAI_ID_PATTERN.matcher(id).matches()) {
                throw new IllegalArgumentException("Ungültiger OAI-Identifier: " + rawId);
            }

            MarcRecordDto tempResult = kohaHandler.getMarcRecord(id);
            
            if (tempResult != null) {
                result.add(tempResult);
            } else {
                LOGGER.warn("Kein MarcRecordDto für identifier='{}' erhalten", id);
            }
        }

        return ResponseEntity.ok(result);
    }
}
