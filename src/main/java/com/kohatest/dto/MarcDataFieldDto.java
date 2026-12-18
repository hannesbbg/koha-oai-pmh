package com.kohatest.dto;

import java.util.List;

public record MarcDataFieldDto(
        List<MarcSubfieldDto> subfield,
        String tag,
        String ind1,
        String ind2
) {}
