package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpServletResponse;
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

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/submissions")
@AllArgsConstructor
public class SubmissionController {

    private final RecommendationService recommendationService;
    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final SubmissionService submissionService;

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

    @GetMapping("/{id}/download")
    public void downloadPdf(@PathVariable("id") Long submissionId, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\"");

        submissionService.createSubmissionDownloadFile(submissionId, response);
    }
}