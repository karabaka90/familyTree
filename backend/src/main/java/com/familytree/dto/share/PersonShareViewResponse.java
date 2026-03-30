package com.familytree.dto.share;

import com.familytree.dto.person.PersonResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonShareViewResponse {

    private PersonResponse person;
    private Long treeId;
    private String treeName;
}
