package com.familytree.dto.person;

import com.familytree.domain.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonResponse {

    private UUID id;
    private String commercialId;
    private Long treeId;
    private String firstName;
    private String lastName;
    private String usualName;
    private LocalDate birthDate;
    private String birthDateApprox;
    private Gender gender;
    private boolean alive;
    private String birthPlace;
    private String contact;
    private String imageUrl;
    private Long createdByUserId;
}
