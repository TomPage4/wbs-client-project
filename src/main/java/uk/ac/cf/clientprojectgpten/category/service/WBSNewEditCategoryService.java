package uk.ac.cf.clientprojectgpten.category.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditCategoryService {

    CategoryRepository categoryRepository;

    public void createQuestion(Category form) {
        validateCategoryForm(form);

        Category newCategory = new Category();

        newCategory.setName(form.getName().trim());
        newCategory.setDescription(
                form.getDescription() != null ? form.getDescription().trim() : null
        );
        newCategory.setCreatedAt(LocalDateTime.now());
        newCategory.setUpdatedAt(LocalDateTime.now());

        categoryRepository.save(newCategory);
    }

    public Category buildEditForm(Long categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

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

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }
        validateCategoryForm(form);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        category.setName(form.getName());
        category.setDescription(form.getDescription());
        category.setUpdatedAt(LocalDateTime.now());

        categoryRepository.save(category);
    }

    public void deleteQuestion(Long categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        categoryRepository.delete(category);
    }

    private void validateCategoryForm(Category form) {
        if (form == null) {
            throw new IllegalArgumentException("Category form must not be null");
        }

        if (form.getName() == null || form.getName().trim().isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        if (form.getName().length() > 100) {
            throw new IllegalArgumentException("Category name too long");
        }

        if (form.getDescription() != null && form.getDescription().length() > 500) {
            throw new IllegalArgumentException("Category description too long");
        }
    }
}
