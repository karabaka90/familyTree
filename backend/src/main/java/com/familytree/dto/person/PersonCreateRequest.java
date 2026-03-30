package com.familytree.dto.person;

import com.familytree.domain.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PersonCreateRequest {

    @NotNull
    private Long treeId;

    @NotBlank
    @Size(max = 120)
    private String firstName;

    @NotBlank
    @Size(max = 120)
    private String lastName;

    @Size(max = 120)
    private String usualName;

    private LocalDate birthDate;

    @Size(max = 80)
    private String birthDateApprox;

    @NotNull
    private Gender gender;

    private boolean alive = true;

    @Size(max = 300)
    private String birthPlace;

    @Size(max = 500)
    private String contact;

    @Size(max = 200000)
    private String imageUrl;
}
