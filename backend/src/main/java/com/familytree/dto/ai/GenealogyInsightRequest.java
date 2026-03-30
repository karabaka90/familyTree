package com.familytree.dto.ai;

import lombok.Data;

@Data
public class GenealogyInsightRequest {

    /** Optional second tree to compare for possible name overlap / common lines. */
    private Long compareTreeId;

    /** Requested output language for insights: "fr" or "ar". Default: "fr". */
    private String language;
}
