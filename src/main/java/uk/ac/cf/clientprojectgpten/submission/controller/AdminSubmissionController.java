package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.submission.service.AdminSubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminSubmissionController {

    private final SubmissionViewService submissionViewService;
    private final AdminSubmissionService adminSubmissionService;

    @GetMapping("/submissions/{submissionId}/complete")
    public String completeSubmissionAdminGet(@PathVariable Long submissionId, Model model) {
        submissionViewService.populateModelForSubmission(submissionId, model);
        UserAccount user = adminSubmissionService.findUserBySubmissionId(submissionId);
        model.addAttribute("user", user);

        return "admin/result";
    }

    @GetMapping("/submissions/{id}/download")
    public void downloadPdf(@PathVariable("id") Long submissionId, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\"");
        UserAccount user = adminSubmissionService.findUserBySubmissionId(submissionId);
        adminSubmissionService.adminCreateSubmissionDownloadFile(submissionId, user, response);
    }

    @GetMapping("/submissions/{id}/pdf")
    public void viewPdf(@PathVariable("id") Long submissionId, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"submission-" + submissionId + ".pdf\"");

        UserAccount user = adminSubmissionService.findUserBySubmissionId(submissionId);
        adminSubmissionService.adminCreateSubmissionDownloadFile(submissionId, user, response);
    }
}
