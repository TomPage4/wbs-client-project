package uk.ac.cf.clientprojectgpten.question.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.question.dto.WBSViewQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.service.WBSViewQuestionService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSViewQuestionController {

    private final WBSViewQuestionService wbsViewQuestionService;

    @GetMapping("/{categoryId}/questions")
    public String showQuestions(
            @PathVariable Long categoryId,
            Model model
    ) {
        List<WBSViewQuestionDTO> wbsViewQuestionDTO =  wbsViewQuestionService.getQuestions(
                categoryId
        );

        String category = wbsViewQuestionService.findCategoryNameById(categoryId);

        model.addAttribute("questions", wbsViewQuestionDTO);
        model.addAttribute("category", category);

        return "wbs/view-questions";
    }
}
