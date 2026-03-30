package com.familytree.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsightMatchResponse {

    private String personLabel;
    private String otherPersonLabel;
    private String confidence;
    private Integer score;
    private String reason;
    private Long otherTreeId;
    private String otherTreeName;
    private Long ownerUserId;
    private String ownerEmail;
}
