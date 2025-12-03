package uk.ac.cf.clientprojectgpten.questions;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/questions")
public class QuestionsController {

    @Autowired
    private QuestionsRepository questionsRepository;

    @GetMapping
    public String showQuestions(Model model) {
        model.addAttribute("questions", questionsRepository.findAll());
        return "editquestions";
    }


    @PostMapping("/add")
    @ResponseBody
    public Questions addQuestion(@RequestParam String text, @RequestParam Long category_id) {
        Questions q = new Questions();
        q.setText(text);
        q.setInfo("");
        q.setIsStart(false);
        q.setCreated_at(LocalDateTime.now());
        q.setUpdated_at(LocalDateTime.now());
        q.setCategory_id(category_id);
        return questionsRepository.save(q);
    }

    @PostMapping("/edit/{id}")
    @ResponseBody
    public Questions editQuestion(@PathVariable Long id, @RequestParam String text) {
        Questions q = questionsRepository.findById(id).orElseThrow();
        q.setText(text);
        q.setUpdated_at(LocalDateTime.now());
        return questionsRepository.save(q);
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public void deleteQuestion(@PathVariable Long id) {
        questionsRepository.deleteById(id);
    }
}
