package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.submission.service.QuestionNavigationService;
import uk.ac.cf.clientprojectgpten.question.model.Question;

import java.util.Map;

@RestController
@RequestMapping("/api/submission")
@RequiredArgsConstructor
public class QuestionNavigationController {

    private final QuestionNavigationService backService;

    @PostMapping("/{submissionId}/back")
    public Map<String, Object> goBack(@PathVariable Long submissionId) {

        Question previousQuestion = backService.goBack(submissionId);

        if (previousQuestion == null) {
            return Map.of("message", "No previous question found");
        }

        return Map.of(
                "questionId", previousQuestion.getId(),
                "text", previousQuestion.getText()
        );
    }
}