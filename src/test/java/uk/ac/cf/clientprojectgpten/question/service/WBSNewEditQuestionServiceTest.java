package uk.ac.cf.clientprojectgpten.question.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSNewEditQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSNewEditQuestionServiceTest {

    @Mock
    private WBSViewQuestionRepository wbsViewQuestionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private OutcomeRepository outcomeRepository;

    @InjectMocks
    private WBSNewEditQuestionService wbsNewEditQuestionService;

    @Test
    void createQuestion_withNextQuestionBranchesSavesQuestionWithLinks() {
        // GIVEN a valid category id and form with yes and no next question ids WHEN createQuestion is called THEN a question is saved with trimmed text info and next-question links

        Long categoryId = 1L;

        Category category = new Category();
        category.setId(categoryId);
        category.setName("ABO Grouping");

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        Question yesNextQuestion = new Question();
        yesNextQuestion.setId(2L);

        Question noNextQuestion = new Question();
        noNextQuestion.setId(3L);

        when(wbsViewQuestionRepository.findById(2L)).thenReturn(Optional.of(yesNextQuestion));
        when(wbsViewQuestionRepository.findById(3L)).thenReturn(Optional.of(noNextQuestion));

        WBSNewEditQuestionDTO form = new WBSNewEditQuestionDTO();
        form.setText("  Question text  ");
        form.setInfo("  Info text  ");
        form.setYesNextQuestionId(2L);
        form.setNoNextQuestionId(3L);

        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);

        wbsNewEditQuestionService.createQuestion(categoryId, form);

        verify(wbsViewQuestionRepository).save(questionCaptor.capture());
        Question savedQuestion = questionCaptor.getValue();

        assertEquals("Question text", savedQuestion.getText());
        assertEquals("Info text", savedQuestion.getInfo());
        assertSame(category, savedQuestion.getCategory());
        assertNotNull(savedQuestion.getCreatedAt());
        assertNotNull(savedQuestion.getUpdatedAt());
        assertSame(yesNextQuestion, savedQuestion.getYesNextQuestion());
        assertSame(noNextQuestion, savedQuestion.getNoNextQuestion());
        assertNull(savedQuestion.getYesOutcome());
        assertNull(savedQuestion.getNoOutcome());
    }

    @Test
    void buildEditForm_populatesDtoFromExistingQuestionWithMixedBranches() {
        // GIVEN an existing question with yes next question and no outcome WHEN buildEditForm is called THEN DTO is populated with matching fields

        Long questionId = 10L;

        Question yesNextQuestion = new Question();
        yesNextQuestion.setId(20L);

        Outcome noOutcome = new Outcome();
        noOutcome.setComplexity(Complexity.COMPLEX);
        noOutcome.setDefaultExplanation("No outcome explanation");

        Question question = new Question();
        question.setId(questionId);
        question.setText("Existing text");
        question.setInfo("Existing info");
        question.setYesNextQuestion(yesNextQuestion);
        question.setNoOutcome(noOutcome);

        when(wbsViewQuestionRepository.findById(questionId)).thenReturn(Optional.of(question));

        WBSNewEditQuestionDTO result = wbsNewEditQuestionService.buildEditForm(questionId);

        assertNotNull(result);
        assertEquals("Existing text", result.getText());
        assertEquals("Existing info", result.getInfo());
        assertEquals(20L, result.getYesNextQuestionId());
        assertNull(result.getYesOutcomeComplexity());
        assertNull(result.getYesOutcomeExplanation());
        assertEquals(Complexity.COMPLEX, result.getNoOutcomeComplexity());
        assertEquals("No outcome explanation", result.getNoOutcomeExplanation());
    }

    @Test
    void updateQuestion_withNextQuestionsClearsOutcomesAndSaves() {

//        GIVEN
        Long categoryId = 1L;
        Long questionId = 5L;

        Category category = new Category();
        category.setId(categoryId);

        Question yesNextQuestion = new Question();
        yesNextQuestion.setId(100L);

        Question noNextQuestion = new Question();
        noNextQuestion.setId(200L);

        Outcome previousYesOutcome = new Outcome();
        Outcome previousNoOutcome = new Outcome();

        Question existingQuestion = new Question();
        existingQuestion.setId(questionId);
        existingQuestion.setCategory(category);
        existingQuestion.setYesOutcome(previousYesOutcome);
        existingQuestion.setNoOutcome(previousNoOutcome);

//        WHEN
        when(wbsViewQuestionRepository.findById(questionId)).thenReturn(Optional.of(existingQuestion));
        when(wbsViewQuestionRepository.findById(100L)).thenReturn(Optional.of(yesNextQuestion));
        when(wbsViewQuestionRepository.findById(200L)).thenReturn(Optional.of(noNextQuestion));

        WBSNewEditQuestionDTO form = new WBSNewEditQuestionDTO();
        form.setText(" Updated text ");
        form.setInfo(" Updated info ");
        form.setYesNextQuestionId(100L);
        form.setNoNextQuestionId(200L);

        wbsNewEditQuestionService.updateQuestion(categoryId, questionId, form);

//        THEN
        assertEquals("Updated text", existingQuestion.getText());
        assertEquals("Updated info", existingQuestion.getInfo());
        assertSame(yesNextQuestion, existingQuestion.getYesNextQuestion());
        assertSame(noNextQuestion, existingQuestion.getNoNextQuestion());
        assertNull(existingQuestion.getYesOutcome());
        assertNull(existingQuestion.getNoOutcome());
        assertNotNull(existingQuestion.getUpdatedAt());

        verify(wbsViewQuestionRepository).save(existingQuestion);
    }

    @Test
    void deleteQuestion_validIdDeletesQuestion() {


//        GIVEN
        Long questionId = 8L;

        Category category = new Category();
        category.setId(1L);

        Question question = new Question();
        question.setId(questionId);
        question.setCategory(category);

//        WHEN
        when(wbsViewQuestionRepository.findById(questionId)).thenReturn(Optional.of(question));
        wbsNewEditQuestionService.deleteQuestion(questionId);

//        THEN
        verify(wbsViewQuestionRepository).delete(question);
    }

    @Test
    void findAvailableQuestions_filtersOutNullsAndCurrentQuestion() {

//        GIVEN
        Question firstQuestion = new Question();
        firstQuestion.setId(1L);

        Question currentQuestion = new Question();
        currentQuestion.setId(2L);

        Question thirdQuestion = new Question();
        thirdQuestion.setId(3L);

        List<Question> allQuestions = Arrays.asList(
                firstQuestion,
                currentQuestion,
                thirdQuestion,
                null
        );

//        WHEN
        List<Question> available = wbsNewEditQuestionService.findAvailableQuestions(allQuestions, 2L);

//        THEN
        assertNotNull(available);
        assertEquals(2, available.size());
        assertSame(firstQuestion, available.get(0));
        assertSame(thirdQuestion, available.get(1));
    }
}
