package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.validation.Valid;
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
import uk.ac.cf.clientprojectgpten.submission.dto.AnswerForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

@Controller
@RequestMapping("/questionnaire")
@RequiredArgsConstructor
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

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

    // starting a new questionnaire and loading the first question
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

    // handling the yes/no answer and moving to the next question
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

        // if no next question, questionnaire is finished
        if (nextQuestion == null) {
            model.addAttribute("submissionId", submission.getId());
            return "redirect:/submissions/{submissionId}/complete";
        }

        // render the next question
        model.addAttribute("submission", submission);
        model.addAttribute("question", nextQuestion);
        model.addAttribute("form", new AnswerForm());
        return "questionnaire/question";
    }

    @GetMapping("/{submissionId}/question/{questionId}/back")
    public String backQuestion(@PathVariable Long submissionId,
                               @PathVariable Long questionId,
                               Model model) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);

        int lastIndex = submission.getAnswers().size() - 1;

        Question previousQuestion;
        AnswerForm form = new AnswerForm();

        if (lastIndex >= 0) {
            // remove the last answer and prefill the form with it
            SubmissionAnswer lastAnswer = submission.getAnswers().get(lastIndex);
            previousQuestion = lastAnswer.getQuestion();
            form.setAnswer(lastAnswer.isAnswer());

            submission.getAnswers().remove(lastAnswer);
            questionnaireService.deleteAnswer(lastAnswer);
        } else {
            // no previous answer; stay on current question
            previousQuestion = questionnaireService.getQuestion(questionId);
        }

        model.addAttribute("submission", submission);
        model.addAttribute("question", previousQuestion);
        model.addAttribute("form", form);

        return "questionnaire/question";
    }

    @PostMapping("/{submissionId}/restart")
    public String restartQuestionnaire(@PathVariable Long submissionId, Model model) {

        QuestionnaireSubmission submission = questionnaireService.getSubmission(submissionId);

        Question startQuestion = questionnaireService.restartSubmission(submission);

        model.addAttribute("submission", submission);
        model.addAttribute("question", startQuestion);
        model.addAttribute("form", new AnswerForm());

        return "questionnaire/question";
    }



}
