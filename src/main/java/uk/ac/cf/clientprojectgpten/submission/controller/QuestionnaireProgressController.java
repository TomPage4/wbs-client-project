package uk.ac.cf.clientprojectgpten.submission.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.ac.cf.clientprojectgpten.submission.service.QuestionnaireProgressService;

import java.security.Principal;

@Controller
@RequestMapping("/questionnaire")
public class QuestionnaireProgressController {

    private final QuestionnaireProgressService questionnaireProgressService;

    public QuestionnaireProgressController(QuestionnaireProgressService questionnaireProgressService) {
        this.questionnaireProgressService = questionnaireProgressService;
    }

    @PostMapping("/{submissionId}/save-and-exit")
    public String saveAndExit(@PathVariable Long submissionId,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {

        try {
            questionnaireProgressService.saveAndExit(submissionId, principal.getName());
            redirectAttributes.addFlashAttribute(
                    "infoMessage",
                    "Progress saved. You can resume this case later."
            );
        } catch (AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You are not allowed to save this case."
            );
        }

        //redirects to home page
        return "redirect:/";
    }
}
