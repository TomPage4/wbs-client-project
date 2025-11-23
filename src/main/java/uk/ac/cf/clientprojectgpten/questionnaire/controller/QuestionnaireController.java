package uk.ac.cf.clientprojectgpten.questionnaire.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class QuestionnaireController {

    @GetMapping("/questionnaire")
    public String showQuestionnaire(Model model) {

        model.addAttribute("categoryName", "ABO Grouping");
        model.addAttribute("submissionId", 999L);
        model.addAttribute("currentQuestionId", 1L);
        model.addAttribute("text", "Do you have a valid ABO?");

        return "questionnaire";
    }
}