package uk.ac.cf.clientprojectgpten.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WBSPreviousSubmissionDTO {

    private Long submissionId;
    private Long userId;
    private String userName;
    private Long hospitalId;
    private String hospitalName;
    private String category;
    private String completionDate;
}
