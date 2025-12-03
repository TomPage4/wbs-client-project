package uk.ac.cf.clientprojectgpten.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreviousSubmissionDTO {

    private Long submissionId;
    private String category;
    private String completionDate;
}
