package uk.ac.cf.clientprojectgpten.submission.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@AllArgsConstructor
public class SubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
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

    public byte[] createSubmissionDownloadFile(Long submissionId) {

        RecommendationResultDTO recommendationResultDTO = findBySubmissionId(submissionId);

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        List<SubmissionAnswer> answers =
                submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);

        String categoryName = submission.getCategory().getName();

        String finalRecommendation;
        if (recommendationResultDTO.isComplex()) {
            finalRecommendation = "Referral to WBS recommended";
        } else {
            finalRecommendation = "No referral to WBS required";
        }

        String summary;
        if (recommendationResultDTO.isComplex()) {
            summary = "The responses provided indicate that this case requires specialist review by the Welsh Blood Service. Please submit the sample following your local referral procedures.";
        } else {
            summary = "Based on the information provided, the findings are explainable by local transfusion history and do not currently require specialist investigation from the Welsh Blood Service.";
        }

        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append("Questionnaire Results\n");
        stringBuilder.append("---------------------\n\n");
        stringBuilder.append("Category: ").append(categoryName).append("\n");
        stringBuilder.append("Final Recommendation: ").append(finalRecommendation).append("\n");
        stringBuilder.append("Explanation: ").append(recommendationResultDTO.getExplanation()).append("\n");
        stringBuilder.append("Summary: ").append(summary).append("\n\n");
        stringBuilder.append("Your Answers:\n");

        int index = 1;
        for (SubmissionAnswer answer : answers) {
            stringBuilder.append("Q").append(index).append(": ");
            stringBuilder.append(answer.getQuestion().getText());
            stringBuilder.append(" > ").append(answer.isAnswer() ? "Yes" : "No");
            stringBuilder.append("\n");
            index++;
        }

        return stringBuilder.toString().getBytes(StandardCharsets.UTF_8);
    }
}
