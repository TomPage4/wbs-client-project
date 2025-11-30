package uk.ac.cf.clientprojectgpten.specialcase.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSSpecialCaseDTO {

    private Long outcomeId;
    private String category;
    private boolean specialCaseActive;
    private String lastUpdated;
}
