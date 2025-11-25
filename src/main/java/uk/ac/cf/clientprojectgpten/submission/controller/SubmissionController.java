package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.service.RecommendationService;

@Controller
@RequestMapping("/submissions")
@AllArgsConstructor
public class SubmissionController {

    private final RecommendationService recommendationService;

    @PostMapping("/{submissionId}/complete")
    public String completeSubmission(
            @PathVariable Long submissionId,
            @RequestParam("outcomeId") Long outcomeId,
            Model model
    ) {
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

        model.addAttribute("recommendation", result);

        return "result";
    }
}
