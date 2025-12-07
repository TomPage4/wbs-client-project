package uk.ac.cf.clientprojectgpten.category.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class WBSNewEditCategoryService {

    CategoryRepository categoryRepository;

    public Category createQuestion(Category form) {

        Category newCategory = new Category();

        newCategory.setName(form.getName());
        newCategory.setDescription(form.getDescription());
        newCategory.setCreatedAt(LocalDateTime.now());
        newCategory.setUpdatedAt(LocalDateTime.now());

        return categoryRepository.save(newCategory);
    }
}
