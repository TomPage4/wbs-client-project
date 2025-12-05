package uk.ac.cf.clientprojectgpten.question.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.question.dto.WBSQuestionTreeDTO;
import uk.ac.cf.clientprojectgpten.question.service.WBSQuestionTreeService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSQuestionTreeController {

    private final WBSQuestionTreeService wbsQuestionTreeService;

    @GetMapping("/{categoryId}/questions/tree")
    public String showQuestionTree(
            @PathVariable Long categoryId,
            Model model
    ) {

        List<WBSQuestionTreeDTO> wbsQuestionTreeDTOs = wbsQuestionTreeService.getQuestions(
                categoryId
        );

        String category = wbsQuestionTreeService.findCategoryNameById(categoryId);

        String mermaidString = wbsQuestionTreeService.buildMermaidString(categoryId, wbsQuestionTreeDTOs);

        model.addAttribute("category", category);
        model.addAttribute("mermaidString", mermaidString);

        return "wbs/question-tree";
    }
}
