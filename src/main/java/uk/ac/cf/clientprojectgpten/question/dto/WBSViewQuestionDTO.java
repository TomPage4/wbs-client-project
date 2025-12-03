package uk.ac.cf.clientprojectgpten.question.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSViewQuestionDTO {

    private Long questionId;
    private String question;
    private String lastUpdated;
}
