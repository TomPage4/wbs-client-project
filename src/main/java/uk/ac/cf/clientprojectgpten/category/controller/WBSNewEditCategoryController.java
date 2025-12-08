package uk.ac.cf.clientprojectgpten.category.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.service.WBSNewEditCategoryService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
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

    @GetMapping("/categories/{categoryId}/edit")
    public String editCategory(
            @PathVariable Long categoryId,
            Model model
    ) {

        Category categoryForm = wbsNewEditCategoryService.buildEditForm(categoryId);

        model.addAttribute("categoryForm", categoryForm);

        return "wbs/edit-category";
    }

    @PostMapping("/categories/{categoryId}")
    public String updateCategory(
            @PathVariable Long categoryId,
            @ModelAttribute("categoryForm") Category categoryForm
    ) {

        wbsNewEditCategoryService.updateCategory(categoryId, categoryForm);

        return "redirect:/wbs/categories";
    }

    @PostMapping("/categories/{categoryId}/delete")
    public String deleteCategory(
            @PathVariable Long categoryId
    ) {

        wbsNewEditCategoryService.deleteQuestion(categoryId);

        return "redirect:/wbs/categories";
    }
}
