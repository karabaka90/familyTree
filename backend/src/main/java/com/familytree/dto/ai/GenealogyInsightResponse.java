package com.familytree.dto.ai;

import com.familytree.dto.user.UserContactResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenealogyInsightResponse {

    private List<String> relationshipSuggestions;
    private List<String> missingLinks;
    private List<String> commonAncestorHints;
    private List<String> dataQualityNotes;
    private List<InsightMatchResponse> potentialMatches;
    private List<UserContactResponse> contactSuggestions;
    private String aiNarrative;
}
