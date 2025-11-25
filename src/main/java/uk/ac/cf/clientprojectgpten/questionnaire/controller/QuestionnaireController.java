package uk.ac.cf.clientprojectgpten.questionnaire.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;

import java.util.Optional;

@Controller
public class QuestionnaireController {

    private final QuestionRepository questionRepository;

    public QuestionnaireController(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping("/questionnaire")
    public String showQuestionnaire(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long questionId,
            Model model) {

        Question question = null;

        if (categoryId != null) {
            question = questionRepository.findByCategoryIdAndIsStartTrue(categoryId);
        }
        else if (questionId != null) {
            question = questionRepository.findById(questionId).orElse(null);
        }

        if (question == null) {
            return "redirect:/category";
        }

        model.addAttribute("question", question);
        model.addAttribute("categoryName", question.getCategory().getName());
        model.addAttribute("currentQuestionId", question.getId());
        model.addAttribute("text", question.getText());

        return "questionnaire";
    }
}