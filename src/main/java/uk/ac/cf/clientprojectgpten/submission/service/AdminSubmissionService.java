package uk.ac.cf.clientprojectgpten.submission.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.io.IOException;
import java.util.List;

@Service
@AllArgsConstructor
public class AdminSubmissionService {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final SubmissionAnswerRepository submissionAnswerRepository;
    private final RecommendationService recommendationService;
    private final UserAccountRepository userAccountRepository;

    public RecommendationResultDTO findBySubmissionId(Long submissionId) {

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + submissionId));

        if (submission.getFinalOutcome() == null) {
            throw new IllegalStateException("Submission not completed yet");
        }

        Long outcomeId = submission.getFinalOutcome().getId();

        return recommendationService.createRecommendation(outcomeId, submissionId);
    }

    public void adminCreateSubmissionDownloadFile(Long submissionId, UserAccount user, HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        RecommendationResultDTO recommendationResultDTO = findBySubmissionId(submissionId);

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

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font headingFont = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 12);

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("User ID: ")
                .append(user.getId())
                .append("\n")
                .append("User Name: ")
                .append(user.getFirstName())
                .append(" ")
                .append(user.getLastName())
                .append("\n")
                .append("Email: ")
                .append(user.getEmail())
                .append("\n");

        Paragraph pdfTitle = new Paragraph("Questionnaire Results", titleFont);
        pdfTitle.setAlignment(Element.ALIGN_CENTER);
        pdfTitle.setSpacingAfter(20);
        document.add(pdfTitle);

        Paragraph pdfAdmin = new Paragraph("Admin Info:", headingFont);
        pdfAdmin.setSpacingAfter(5);
        document.add(pdfAdmin);

        Paragraph pdfAdminValue = new Paragraph(stringBuilder.toString(), normalFont);
        pdfAdminValue.setSpacingAfter(15);
        document.add(pdfAdminValue);

        Paragraph pdfCategory = new Paragraph("Category:", headingFont);
        pdfCategory.setSpacingAfter(5);
        document.add(pdfCategory);

        Paragraph pdfCategoryValue = new Paragraph(categoryName, normalFont);
        pdfCategoryValue.setSpacingAfter(15);
        document.add(pdfCategoryValue);


        Paragraph pdfRecommendation = new Paragraph("Final Recommendation:", headingFont);
        pdfRecommendation.setSpacingAfter(5);
        document.add(pdfRecommendation);

        Paragraph pdfRecommendationValue = new Paragraph(finalRecommendation, normalFont);
        pdfRecommendationValue.setSpacingAfter(15);
        document.add(pdfRecommendationValue);


        Paragraph pdfExplanation = new Paragraph("Explanation:", headingFont);
        pdfExplanation.setSpacingAfter(5);
        document.add(pdfExplanation);

        Paragraph pdfExplanationValue = new Paragraph(recommendationResultDTO.getExplanation(), normalFont);
        pdfExplanationValue.setSpacingAfter(15);
        document.add(pdfExplanationValue);


        Paragraph pdfSummary = new Paragraph("Summary:", headingFont);
        pdfSummary.setSpacingAfter(5);
        document.add(pdfSummary);

        Paragraph pdfSummaryValue = new Paragraph(summary, normalFont);
        pdfSummaryValue.setSpacingAfter(20);
        document.add(pdfSummaryValue);


        Paragraph qaHeading = new Paragraph("Responses:", headingFont);
        qaHeading.setSpacingAfter(5);
        document.add(qaHeading);

        StringBuilder sb = new StringBuilder();
        int index = 1;

        for (SubmissionAnswer answer : answers) {
            sb.append("Q").append(index).append(": ")
                    .append(answer.getQuestion().getText())
                    .append(" > ")
                    .append(answer.isAnswer() ? "Yes" : "No")
                    .append("\n");
            index++;
        }

        Paragraph pdfQuestions = new Paragraph(sb.toString(), normalFont);
        pdfQuestions.setSpacingAfter(20);
        document.add(pdfQuestions);

        document.close();
    }

    public UserAccount findUserBySubmissionId(Long SubmissionId) {

        QuestionnaireSubmission submission = questionnaireSubmissionRepository.findById(SubmissionId)
                .orElseThrow(() -> new RuntimeException("Could not find submission"));

        return submission.getUser();
    }
}