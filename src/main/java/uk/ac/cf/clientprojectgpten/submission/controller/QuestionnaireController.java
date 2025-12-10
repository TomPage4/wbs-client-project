package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.service.QuestionnaireService;
import uk.ac.cf.clientprojectgpten.submission.dto.AnswerForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;

import java.util.List;

@Controller
@RequestMapping("/questionnaire")
@RequiredArgsConstructor
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    // Discard questionnaire record at landing page
    @PostMapping("/discard/{submissionId}")
    public String discardSubmission(@PathVariable Long submissionId) {
        questionnaireService.deleteSubmission(submissionId);
        return "redirect:/";
    }

    @GetMapping("/start/{categoryId}")
    public String startQuestionnaire(@PathVariable Long categoryId, HttpSession session) {
        UserAccount user = resolveCurrentUser();

        Boolean isEducationMode = (Boolean) session.getAttribute("educationMode");
        if (isEducationMode == null) isEducationMode = false;

        QuestionnaireSubmission submission = questionnaireService.startNewSubmission(
                categoryId,
                user,
                user.getHospital(),
                isEducationMode
        );

        return "redirect:/questionnaire/resume/" + submission.getId();
    }

    // Temp user mock
//    private UserAccount resolveCurrentUser() {
//        UserAccount user = new UserAccount();
//        user.setId(1L);
//
//        Hospital hospital = new Hospital();
//        hospital.setId(1L);
//        hospital.setName("Test Hospital");
//        user.setHospital(hospital);
//
//        return user;
//    }

    private UserAccount resolveCurrentUser() {

        CustomUserDetails principal =
                (CustomUserDetails) SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getPrincipal();

        UserAccount loggedIn = principal.getUser();

        UserAccount user = new UserAccount();
        user.setId(loggedIn.getId());

        Hospital hospital = new Hospital();
        hospital.setId(loggedIn.getHospital().getId());
        user.setHospital(hospital);

        return user;
    }


    // Resume questionnaire
    @GetMapping("/resume/{submissionId}")
    public String resumeQuestionnaire(@PathVariable Long submissionId) {
        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        List<SubmissionAnswer> answers = submission.getAnswers();

        if (answers.isEmpty()) {
            // Case A: No answers yet -> Go to Start Question
            Question startQuestion = questionnaireService.getStartQuestion(submission.getCategory());
            return "redirect:/questionnaire/" + submissionId + "/question/" + startQuestion.getId();
        } else {
            // Case B: Has answers -> Find next step
            SubmissionAnswer lastAnswer = answers.get(answers.size() - 1);
            Question lastQuestion = lastAnswer.getQuestion();

            Question nextQuestion;
            if (lastAnswer.isAnswer()) {
                nextQuestion = lastQuestion.getYesNextQuestion();
            } else {
                nextQuestion = lastQuestion.getNoNextQuestion();
            }

            if (nextQuestion != null) {
                return "redirect:/questionnaire/" + submissionId + "/question/" + nextQuestion.getId();
            } else {
                return "redirect:/submissions/" + submissionId + "/complete";
            }
        }
    }

    // Show a specific question
    @GetMapping("/{submissionId}/question/{questionId}")
    public String showQuestion(@PathVariable Long submissionId,
                               @PathVariable Long questionId,
                               Model model) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        Question question = questionnaireService.getQuestion(questionId);

        // Pre-fill previous answer if it exists
        AnswerForm form = new AnswerForm();
        submission.getAnswers().stream()
                .filter(a -> a.getQuestion().getId().equals(questionId))
                .findFirst()
                .ifPresent(history -> form.setAnswer(history.isAnswer()));

        model.addAttribute("submission", submission);
        model.addAttribute("question", question);
        model.addAttribute("form", form);

        return "questionnaire/question";
    }

    // Handle answer submission
    @PostMapping("/{submissionId}/question/{questionId}")
    public String answerQuestion(@PathVariable Long submissionId,
                                 @PathVariable Long questionId,
                                 @Valid @ModelAttribute("form") AnswerForm form,
                                 BindingResult bindingResult,
                                 Model model) {

        // making sure user selected yes or no
        if (form.getAnswer() == null) {
            bindingResult.rejectValue("answer", "required", "Please select Yes or No.");
        }

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        Question question = questionnaireService.getQuestion(questionId);

        // if validation fails, stay on the same question
        if (bindingResult.hasErrors()) {
            model.addAttribute("submission", submission);
            model.addAttribute("question", question);
            return "questionnaire/question";
        }

        // record the answer and get the next step
        Question nextQuestion =
                questionnaireService.recordAnswerAndGetNext(submission, question, form.getAnswer());

        if (nextQuestion == null) {
            // Completed
            return "redirect:/submissions/" + submissionId + "/complete";
        }

        return "redirect:/questionnaire/" + submission.getId() + "/question/" + nextQuestion.getId();
    }

    // Handle Back button logic
    @GetMapping("/{submissionId}/question/{questionId}/back")
    public String backQuestion(@PathVariable Long submissionId,
                               @PathVariable Long questionId,
                               Model model) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        int lastIndex = submission.getAnswers().size() - 1;

        if (lastIndex >= 0) {
            SubmissionAnswer lastAnswer = submission.getAnswers().get(lastIndex);

            // Remove the last answer from DB
            submission.getAnswers().remove(lastAnswer);
            questionnaireService.deleteAnswer(lastAnswer);

            // Redirect to the previous question
            return "redirect:/questionnaire/" + submissionId + "/question/" + lastAnswer.getQuestion().getId();
        }

        // Fallback
        return "redirect:/questionnaire/" + submissionId + "/question/" + questionId;
    }

    @PostMapping("/{submissionId}/restart")
    public String restartQuestionnaire(@PathVariable Long submissionId) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);

        // Delete submission + answers
        questionnaireService.deleteSubmission(submission);

        // Redirect
        return "redirect:/";
    }


}