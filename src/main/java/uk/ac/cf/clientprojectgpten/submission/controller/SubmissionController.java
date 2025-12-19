package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;

import java.io.IOException;

@Controller
@RequestMapping("/submissions")
@AllArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final SubmissionViewService submissionViewService;

    @GetMapping("/{submissionId}/complete")
    public String completeSubmissionGet(@PathVariable Long submissionId, Model model) {
        submissionViewService.populateModelForSubmission(submissionId, model);
        return "user/result";
    }

    @GetMapping("/{id}/download")
    public void downloadPdf(@PathVariable("id") Long submissionId, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\"");

        submissionService.createSubmissionDownloadFile(submissionId, response);
    }

    @GetMapping("/{id}/pdf")
    public void viewPdf(@PathVariable("id") Long submissionId,
                        HttpServletResponse response) throws IOException {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"submission-" + submissionId + ".pdf\"");

        submissionService.createSubmissionDownloadFile(submissionId, response);
    }
}