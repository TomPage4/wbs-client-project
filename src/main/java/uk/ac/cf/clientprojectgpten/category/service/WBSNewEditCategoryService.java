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

    public Category buildEditForm(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Category returnedCategory = new Category();

        returnedCategory.setName(category.getName());
        returnedCategory.setDescription(category.getDescription());

        return returnedCategory;
    }

    public void updateCategory(
            Long categoryId,
            Category form
    ) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        category.setName(form.getName());
        category.setDescription(form.getDescription());
        category.setUpdatedAt(LocalDateTime.now());

        categoryRepository.save(category);
    }

    public void deleteQuestion(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        categoryRepository.delete(category);
    }
}
