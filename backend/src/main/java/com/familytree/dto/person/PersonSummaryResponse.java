package com.familytree.dto.person;

import com.familytree.domain.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonSummaryResponse {

    private UUID id;
    private String commercialId;
    private Long treeId;
    private String firstName;
    private String lastName;
    private String usualName;
    private String imageUrl;
    private Gender gender;
    private boolean alive;
}
