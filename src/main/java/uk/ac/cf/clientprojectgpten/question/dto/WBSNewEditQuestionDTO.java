package uk.ac.cf.clientprojectgpten.question.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSNewEditQuestionDTO {

    private String text;
    private String info;
    private Long yesNextQuestionId;
    private Complexity yesOutcomeComplexity;
    private String yesOutcomeExplanation;
    private Long noNextQuestionId;
    private Complexity noOutcomeComplexity;
    private String noOutcomeExplanation;
}
