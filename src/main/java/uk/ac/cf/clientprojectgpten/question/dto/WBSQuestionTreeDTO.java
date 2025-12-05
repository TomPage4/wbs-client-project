package uk.ac.cf.clientprojectgpten.question.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSQuestionTreeDTO {

    private Long questionId;
    private String questionText;
    private Long yesNextQuestionId;
    private Long noNextQuestionId;
    private String yesOutcomeText;
    private String noOutcomeText;
    private Long yesOutcomeId;
    private Long noOutcomeId;
    private List<String> yesSpecialCaseText;
    private List<String> noSpecialCaseText;
}
