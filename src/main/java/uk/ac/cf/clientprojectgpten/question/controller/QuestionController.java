package uk.ac.cf.clientprojectgpten.question.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/questions")
public class QuestionController {

    @Autowired
    private QuestionRepository questionRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public String showQuestions(Model model) {
        model.addAttribute("questions", questionRepository.findAll());
        return "editquestions";
    }

    @PostMapping("/add")
    @ResponseBody
    public Question addQuestion(@RequestParam String text, @RequestParam Long category_id) {
        Category category = categoryRepository
                .findById(category_id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Question q = new Question();
        q.setText(text);
        q.setInfo("");
        q.setStart(false);
        q.setCreatedAt(LocalDateTime.now());
        q.setUpdatedAt(LocalDateTime.now());
        q.setCategory(category);
        return questionRepository.save(q);
    }

    @PostMapping("/edit/{id}")
    @ResponseBody
    public Question editQuestion(@PathVariable Long id, @RequestParam String text) {
        Question q = questionRepository.findById(id).orElseThrow();
        q.setText(text);
        q.setUpdatedAt(LocalDateTime.now());
        return questionRepository.save(q);
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public void deleteQuestion(@PathVariable Long id) {
        questionRepository.deleteById(id);
    }
}
