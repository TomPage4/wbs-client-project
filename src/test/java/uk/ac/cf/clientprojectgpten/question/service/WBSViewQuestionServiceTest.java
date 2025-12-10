package uk.ac.cf.clientprojectgpten.question.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSViewQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WBSViewQuestionServiceTest {

    @Mock
    private WBSViewQuestionRepository wbsViewQuestionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private WBSViewQuestionService wbsViewQuestionService;

    @Test
    void getQuestions_mapsQuestionsToDTOsWithFormattedDates() {

//        GIVEN
        Long categoryId = 1L;

        Question firstQuestion = new Question();
        firstQuestion.setId(10L);
        firstQuestion.setText("First question?");
        firstQuestion.setUpdatedAt(LocalDateTime.of(2024, 1, 5, 10, 0));
        Question secondQuestion = new Question();
        secondQuestion.setId(20L);
        secondQuestion.setText("Second question?");
        secondQuestion.setUpdatedAt(LocalDateTime.of(2024, 2, 6, 12, 30));
        List<Question> storedQuestions = Arrays.asList(firstQuestion, secondQuestion);

//        WHEN
        when(wbsViewQuestionRepository.findByCategoryId(categoryId)).thenReturn(storedQuestions);
        List<WBSViewQuestionDTO> result = wbsViewQuestionService.getQuestions(categoryId);

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());
        WBSViewQuestionDTO firstDto = result.get(0);
        assertEquals(10L, firstDto.getQuestionId());
        assertEquals("First question?", firstDto.getQuestion());
        assertEquals("05/01/2024", firstDto.getLastUpdated());
        WBSViewQuestionDTO secondDto = result.get(1);
        assertEquals(20L, secondDto.getQuestionId());
        assertEquals("Second question?", secondDto.getQuestion());
        assertEquals("06/02/2024", secondDto.getLastUpdated());
        verify(wbsViewQuestionRepository).findByCategoryId(categoryId);
    }

    @Test
    void getQuestions_withNoQuestionsReturnsEmptyList() {

//        GIVEN
        Long categoryId = 2L;

//        WHEN
        when(wbsViewQuestionRepository.findByCategoryId(categoryId)).thenReturn(Collections.emptyList());
        List<WBSViewQuestionDTO> result = wbsViewQuestionService.getQuestions(categoryId);

//        THEN
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(wbsViewQuestionRepository).findByCategoryId(categoryId);
    }

    @Test
    void findCategoryNameById_returnsNameWhenCategoryExists() {

//        GIVEN
        Long categoryId = 3L;
        Category category = new Category();
        category.setId(categoryId);
        category.setName("ABO Grouping");

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        String name = wbsViewQuestionService.findCategoryNameById(categoryId);

//        THEN
        assertEquals("ABO Grouping", name);
        verify(categoryRepository).findById(categoryId);
    }

    @Test
    void findCategoryNameById_throwsRuntimeExceptionWhenCategoryNotFound() {

//        GIVEN
        Long categoryId = 4L;

//        WHEN
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> wbsViewQuestionService.findCategoryNameById(categoryId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category not found"));
        verify(categoryRepository).findById(categoryId);
    }
}
