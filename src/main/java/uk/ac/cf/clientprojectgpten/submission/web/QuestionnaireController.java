package uk.ac.cf.clientprojectgpten.submission.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.service.QuestionnaireService;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/questionnaire")
@RequiredArgsConstructor
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    // discard questionnaire record at landing page
    @PostMapping("/discard/{submissionId}")
    public String discardSubmission(@PathVariable Long submissionId) {
        questionnaireService.deleteSubmission(submissionId);
        return "redirect:/";
    }

    // temp user until auth is added
    private UserAccount resolveCurrentUser() {
        UserAccount user = new UserAccount();
        user.setId(1L);
        return user;
    }

    // temp hospital until proper selection exists
    private Hospital resolveCurrentHospital() {
        Hospital hospital = new Hospital();
        hospital.setId(1L);
        return hospital;
    }

    // Start new questionnaire
    @GetMapping("/start/{categoryId}")
    public String startQuestionnaire(@PathVariable Long categoryId, Model model) {
        UserAccount user = resolveCurrentUser();
        Hospital hospital = resolveCurrentHospital();

        QuestionnaireSubmission submission =
                questionnaireService.startNewSubmission(categoryId, user, hospital);

        Question startQuestion =
                questionnaireService.getStartQuestion(submission.getCategory());

        model.addAttribute("submission", submission);
        model.addAttribute("question", startQuestion);
        model.addAttribute("form", new AnswerForm());

        return "questionnaire/question";
    }

    // Resume questionnaire (Go to NEXT question based on last answer)
    @GetMapping("/resume/{submissionId}")
    public String resumeQuestionnaire(@PathVariable Long submissionId) {
        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        List<SubmissionAnswer> answers = submission.getAnswers();

        if (answers.isEmpty()) {
            // Case A: No answers yet -> Go to Q1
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

    // Show a specific question (Used by Start, Resume, Next, and Back)
    @GetMapping("/{submissionId}/question/{questionId}")
    public String showQuestion(@PathVariable Long submissionId,
                               @PathVariable Long questionId,
                               Model model) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        Question question = questionnaireService.getQuestion(questionId);

        // Pre-fill previous answer if it exists (for Back button UX)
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

        if (form.getAnswer() == null) {
            bindingResult.rejectValue("answer", "required", "Please select Yes or No.");
        }

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);
        Question question = questionnaireService.getQuestion(questionId);

        if (bindingResult.hasErrors()) {
            model.addAttribute("submission", submission);
            model.addAttribute("question", question);
            return "questionnaire/question";
        }

        // Record answer and determine next step
        Question nextQuestion =
                questionnaireService.recordAnswerAndGetNext(submission, question, form.getAnswer());

        if (nextQuestion == null) {
            model.addAttribute("submissionId", submission.getId());
            return "redirect:/submissions/" + submissionId + "/complete";
        }

        return "redirect:/questionnaire/" + submission.getId() + "/question/" + nextQuestion.getId();
    }

    // Handle Back button logic (Undo last answer)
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

            // Redirect to the question we just removed answer for (the previous question)
            return "redirect:/questionnaire/" + submissionId + "/question/" + lastAnswer.getQuestion().getId();
        }

        // Fallback if at start
        return "redirect:/questionnaire/" + submissionId + "/question/" + questionId;
    }
}