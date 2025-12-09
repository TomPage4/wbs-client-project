package uk.ac.cf.clientprojectgpten.category.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSNewEditCategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private WBSNewEditCategoryService wbsNewEditCategoryService;

    @Test
    void createQuestion_validFormSavesTrimmedCategoryWithTimestamps() {

//        GIVEN
        Category form = new Category();
        form.setName("  ABO Grouping  ");
        form.setDescription("  Description text  ");
        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);

//        WHEN
        wbsNewEditCategoryService.createQuestion(form);
        verify(categoryRepository).save(categoryCaptor.capture());
        Category savedCategory = categoryCaptor.getValue();

//        THEN
        assertEquals("ABO Grouping", savedCategory.getName());
        assertEquals("Description text", savedCategory.getDescription());
        assertNotNull(savedCategory.getCreatedAt());
        assertNotNull(savedCategory.getUpdatedAt());
    }

    @Test
    void createQuestion_nullFormThrowsIllegalArgumentException() {

//        GIVEN / WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.createQuestion(null)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category form must not be null"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void createQuestion_blankNameThrowsIllegalArgumentException() {

//        GIVEN
        Category form = new Category();
        form.setName("   ");
        form.setDescription("Some description");

//        WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.createQuestion(form)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category name is required"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void createQuestion_nameTooLongThrowsIllegalArgumentException() {

//        GIVEN
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < 101; index++) {
            builder.append('a');
        }
        Category form = new Category();
        form.setName(builder.toString());
        form.setDescription("Description");

//        WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.createQuestion(form)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category name too long"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void createQuestion_descriptionTooLongThrowsIllegalArgumentException() {

//        GIVEN
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < 501; index++) {
            builder.append('b');
        }

        Category form = new Category();
        form.setName("Valid name");
        form.setDescription(builder.toString());

//        WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.createQuestion(form)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category description too long"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void buildEditForm_validIdReturnsCopyWithNameAndDescription() {

//        GIVEN
        Long categoryId = 5L;
        Category storedCategory = new Category();
        storedCategory.setId(categoryId);
        storedCategory.setName("ABO Grouping");
        storedCategory.setDescription("Description text");

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(storedCategory));
        Category form = wbsNewEditCategoryService.buildEditForm(categoryId);

//        THEN
        assertNotNull(form);
        assertEquals("ABO Grouping", form.getName());
        assertEquals("Description text", form.getDescription());
        assertNotSame(storedCategory, form);
    }

    @Test
    void buildEditForm_invalidIdThrowsIllegalArgumentException() {

//        GIVEN / WHEN
        IllegalArgumentException nullException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.buildEditForm(null)
        );
        IllegalArgumentException negativeException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.buildEditForm(0L)
        );

//        THEN
        assertTrue(nullException.getMessage().contains("Invalid category ID"));
        assertTrue(negativeException.getMessage().contains("Invalid category ID"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void buildEditForm_missingCategoryThrowsIllegalArgumentException() {

//        GIVEN
        Long categoryId = 10L;

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.buildEditForm(categoryId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category not found"));
    }

    @Test
    void updateCategory_validUpdatesCategoryAndSaves() {

//        GIVEN
        Long categoryId = 3L;
        Category existingCategory = new Category();
        existingCategory.setId(categoryId);
        existingCategory.setName("Old name");
        existingCategory.setDescription("Old description");
        Category form = new Category();
        form.setName("New name");
        form.setDescription("New description");

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
        wbsNewEditCategoryService.updateCategory(categoryId, form);

//        GIVEN
        assertEquals("New name", existingCategory.getName());
        assertEquals("New description", existingCategory.getDescription());
        assertNotNull(existingCategory.getUpdatedAt());
        verify(categoryRepository).save(existingCategory);
    }

    @Test
    void updateCategory_invalidIdThrowsIllegalArgumentException() {

//        GIVEN
        Category form = new Category();
        form.setName("Name");

//        WHEN
        IllegalArgumentException nullException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.updateCategory(null, form)
        );
        IllegalArgumentException negativeException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.updateCategory(0L, form)
        );

//        THEN
        assertTrue(nullException.getMessage().contains("Invalid category ID"));
        assertTrue(negativeException.getMessage().contains("Invalid category ID"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void updateCategory_missingCategoryThrowsIllegalArgumentException() {

//        GIVEN
        Long categoryId = 15L;
        Category form = new Category();
        form.setName("Name");

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.updateCategory(categoryId, form)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category not found"));
    }

    @Test
    void deleteQuestion_validIdDeletesCategory() {

//        GIVEN
        Long categoryId = 7L;
        Category existingCategory = new Category();
        existingCategory.setId(categoryId);

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingCategory));
        wbsNewEditCategoryService.deleteQuestion(categoryId);

//        THEN
        verify(categoryRepository).delete(existingCategory);
    }

    @Test
    void deleteQuestion_invalidIdThrowsIllegalArgumentException() {

//        GIVEN / WHEN
        IllegalArgumentException nullException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.deleteQuestion(null)
        );
        IllegalArgumentException negativeException = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.deleteQuestion(0L)
        );

//        THEN
        assertTrue(nullException.getMessage().contains("Invalid category ID"));
        assertTrue(negativeException.getMessage().contains("Invalid category ID"));
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void deleteQuestion_missingCategoryThrowsIllegalArgumentException() {

//        GIVEN
        Long categoryId = 9L;

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> wbsNewEditCategoryService.deleteQuestion(categoryId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category not found"));
    }
}
