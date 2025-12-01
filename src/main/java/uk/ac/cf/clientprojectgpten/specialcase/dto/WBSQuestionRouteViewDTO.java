package uk.ac.cf.clientprojectgpten.specialcase.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSQuestionRouteViewDTO {

    private List<String> questions;
    private boolean hasSpecialCase;
    private Long specialCaseId;
    private String action;
    private List<Long> questionIds;
    private List<Boolean> expectedAnswers;
}
