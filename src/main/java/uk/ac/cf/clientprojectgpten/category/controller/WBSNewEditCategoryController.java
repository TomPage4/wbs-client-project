package uk.ac.cf.clientprojectgpten.category.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.service.WBSNewEditCategoryService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSNewEditCategoryController {

    private final WBSNewEditCategoryService wbsNewEditCategoryService;

    @GetMapping("/categories/new")
    public String newCategory(Model model) {

        model.addAttribute("categoryForm", new Category());

        return "wbs/new-category";
    }

    @PostMapping("/categories")
    public String createCategory(
            @ModelAttribute("categoryForm") Category categoryForm
    ) {

        wbsNewEditCategoryService.createQuestion(categoryForm);
        return "redirect:/wbs/categories";
    }
}
