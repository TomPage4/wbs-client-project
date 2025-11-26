package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

@Service
@AllArgsConstructor
public class SubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final RecommendationService recommendationService;

    public RecommendationResultDTO findBySubmissionId(Long submissionId) {

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        if (submission.getFinalOutcome() == null) {
            throw new IllegalStateException("Submission not completed yet");
        }

        Long outcomeId = submission.getFinalOutcome().getId();

        return recommendationService.createRecommendation(outcomeId, submissionId);
    }
}
