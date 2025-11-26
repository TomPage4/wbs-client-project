package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.service.RecommendationService;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionService;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/submissions")
@AllArgsConstructor
public class SubmissionController {

    private final RecommendationService recommendationService;
    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final SubmissionService submissionService;

    @PostMapping("/{submissionId}/complete")
    public String completeSubmission(
            @PathVariable Long submissionId,
            @RequestParam("outcomeId") Long outcomeId,
            Model model
    ) {
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        List<SubmissionAnswer> answers = submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);

        model.addAttribute("recommendation", result);
        model.addAttribute("submission", submission);
        model.addAttribute("categoryName", submission.getCategory().getName());
        model.addAttribute("answers", answers);

        return "result";
    }

    @GetMapping("/{submissionId}/complete")
    public String completeSubmissionGet(@PathVariable Long submissionId, Model model) {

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

        return "result";
    }

    @GetMapping("{id}/download")
    public ResponseEntity<byte[]> downloadSubmission(@PathVariable("id") Long submissionId) {

        RecommendationResultDTO recommendationResultDTO = submissionService.findBySubmissionId(submissionId);

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        List<SubmissionAnswer> answers = submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);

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
        for (SubmissionAnswer ans : answers) {
            stringBuilder.append("Q").append(index).append(": ");
            stringBuilder.append(ans.getQuestion().getText());
            stringBuilder.append(" > ").append(ans.isAnswer() ? "Yes" : "No");
            stringBuilder.append("\n");
            index++;
        }

        byte[] fileBytes = stringBuilder.toString().getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(
                ContentDisposition
                        .attachment()
                        .filename("submission-" + submissionId + ".txt")
                        .build()
        );

        return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
    }
}