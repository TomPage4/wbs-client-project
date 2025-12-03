package uk.ac.cf.clientprojectgpten.submission.dto;

/**
 * DTO used to bind a single yes/no answer.
 * Boolean type so "no selection" is distinguishable (null) for validation.
 */
public class AnswerForm {

    private Boolean answer;

    public Boolean getAnswer() {
        return answer;
    }

    public void setAnswer(Boolean answer) {
        this.answer = answer;
    }
}
