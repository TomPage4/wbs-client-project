package uk.ac.cf.clientprojectgpten.question.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSViewQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class WBSViewQuestionService {

    WBSViewQuestionRepository wbsViewQuestionRepository;
    CategoryRepository categoryRepository;

    public List<WBSViewQuestionDTO> getQuestions(Long categoryId) {

        List<Question> allQuestions = wbsViewQuestionRepository.findByCategoryId(categoryId);

        List<WBSViewQuestionDTO> questionDTOs = new ArrayList<>();

        for (Question question : allQuestions) {

            String lastUpdated = question.getUpdatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            WBSViewQuestionDTO wbsViewQuestionDTO = new WBSViewQuestionDTO(
                    question.getId(),
                    question.getText(),
                    lastUpdated
            );

            questionDTOs.add(wbsViewQuestionDTO);
        }
        return questionDTOs;
    }

    public String findCategoryNameById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return category.getName();
    }
}
