package uk.ac.cf.clientprojectgpten.question.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.question.dto.WBSNewEditQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;
import uk.ac.cf.clientprojectgpten.question.service.WBSNewEditQuestionService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSNewEditQuestionController {

    private final WBSNewEditQuestionService wbsNewEditQuestionService;
    private final WBSViewQuestionRepository wbsViewQuestionRepository;

    @GetMapping("/{categoryId}/questions/new")
    public String newQuestion(@PathVariable Long categoryId,
                              Model model
    ) {

        WBSNewEditQuestionDTO form = new WBSNewEditQuestionDTO();
        String categoryName = wbsNewEditQuestionService.getCategoryName(categoryId);

        List<Question> availableQuestions =
                wbsViewQuestionRepository.findByCategoryId(categoryId);

        model.addAttribute("categoryId", categoryId);
        model.addAttribute("category", categoryName);
        model.addAttribute("questionForm", form);
        model.addAttribute("availableQuestions", availableQuestions);

        return "wbs/new-question";
    }

    @PostMapping("/{categoryId}/questions")
    public String createQuestion(@PathVariable Long categoryId,
                                 @ModelAttribute("questionForm") WBSNewEditQuestionDTO questionForm
    ) {

        wbsNewEditQuestionService.createQuestion(categoryId, questionForm);
        return "redirect:/wbs/" + categoryId + "/questions";
    }

    @GetMapping("/{categoryId}/questions/{questionId}/edit")
    public String editQuestion(@PathVariable Long categoryId,
                               @PathVariable Long questionId,
                               Model model
    ) {

        WBSNewEditQuestionDTO form = wbsNewEditQuestionService.buildEditForm(questionId);
        String categoryName = wbsNewEditQuestionService.getCategoryName(categoryId);

        List<Question> allQuestions = wbsViewQuestionRepository.findByCategoryId(categoryId);

        List<Question> availableQuestions = new ArrayList<>();
        for (Question question : allQuestions) {
            if (!question.getId().equals(questionId)) {
                availableQuestions.add(question);
            }
        }

        model.addAttribute("categoryId", categoryId);
        model.addAttribute("questionId", questionId);
        model.addAttribute("category", categoryName);
        model.addAttribute("questionForm", form);
        model.addAttribute("availableQuestions", availableQuestions);

        return "wbs/edit-question";
    }

    @PostMapping("/{categoryId}/questions/{questionId}")
    public String updateQuestion(@PathVariable Long categoryId,
                                 @PathVariable Long questionId,
                                 @ModelAttribute("questionForm") WBSNewEditQuestionDTO questionForm
    ) {

        wbsNewEditQuestionService.updateQuestion(categoryId, questionId, questionForm);
        return "redirect:/wbs/" + categoryId + "/questions";
    }


    @PostMapping("/{categoryId}/questions/{questionId}/delete")
    public String deleteQuestion(@PathVariable Long categoryId,
                                 @PathVariable Long questionId
    ) {

        wbsNewEditQuestionService.deleteQuestion(questionId);
        return "redirect:/wbs/" + categoryId + "/questions";
    }
}

