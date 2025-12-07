package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionViewService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final RecommendationService recommendationService;

    public void populateModelForSubmission(Long submissionId, Model model) {
        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        if (submission.getFinalOutcome() == null) {
            throw new IllegalStateException("Submission " + submissionId + " has no final outcome yet");
        }

        Long outcomeId = submission.getFinalOutcome().getId();
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);
        List<SubmissionAnswer> answers = submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);

        model.addAttribute("recommendation", result);
        model.addAttribute("submission", submission);
        model.addAttribute("categoryName", submission.getCategory().getName());
        model.addAttribute("answers", answers);
    }
}
