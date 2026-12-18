package com.kohatest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Katalogdatensatz auf Root-Ebene")
public record MarcRecordDto(
        String leader,
        List<MarcControlFieldDto> controlfield,
        List<MarcDataFieldDto> datafield
) {}
