package uk.ac.cf.clientprojectgpten.category.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSViewCategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping("/categories")
    public String showCategories(Model model) {

        List<Category> categories = categoryRepository.findAll();

        model.addAttribute("categories", categories);

        return "wbs/view-categories";
    }
}
