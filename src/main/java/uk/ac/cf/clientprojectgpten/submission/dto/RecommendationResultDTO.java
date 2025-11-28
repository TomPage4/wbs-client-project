package uk.ac.cf.clientprojectgpten.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResultDTO {

    private Long submissionId;
    private Long outcomeId;
    private boolean complex;
//    private String title;
    private String explanation;
    private Long specialCaseId;
}
