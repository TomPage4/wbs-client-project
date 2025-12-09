package uk.ac.cf.clientprojectgpten.general.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/wbs/export")
@RequiredArgsConstructor
public class WBSExportController {

    private final QuestionnaireSubmissionRepository submissionRepository;

    @GetMapping("/csv")
    public void exportToCSV(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"wbs_submissions_data.csv\"");

        List<QuestionnaireSubmission> submissions = submissionRepository.findAll();

        try (PrintWriter writer = response.getWriter()) {
            // CSV Header
            writer.println("ID,Hospital,Category,Status,Outcome,Complexity,Special Case,Is Education,Date");

            // CSV Data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (QuestionnaireSubmission sub : submissions) {
                writer.printf("%d,%s,%s,%s,%s,%s,%s,%s,%s%n",
                        sub.getId(),
                        escapeSpecialCharacters(sub.getHospital().getName()),
                        escapeSpecialCharacters(sub.getCategory().getName()),
                        sub.getSubmissionStatus(),
                        sub.getFinalOutcome() != null ? escapeSpecialCharacters(sub.getFinalOutcome().getDefaultExplanation()) : "N/A",
                        sub.getFinalOutcome() != null ? sub.getFinalOutcome().getComplexity() : "N/A",
                        sub.getAppliedSpecialCase() != null ? escapeSpecialCharacters(sub.getAppliedSpecialCase().getUpdatedExplanation()) : "None",
                        sub.isEducation() ? "Yes" : "No",
                        sub.getCreatedAt().format(formatter)
                );
            }
        }
    }

    private String escapeSpecialCharacters(String data) {
        if (data == null) return "";
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }
}