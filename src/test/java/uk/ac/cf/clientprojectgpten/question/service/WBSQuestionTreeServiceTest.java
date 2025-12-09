package uk.ac.cf.clientprojectgpten.question.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.dto.WBSQuestionTreeDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSQuestionTreeRepository;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSQuestionTreeServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private WBSQuestionTreeRepository wbsQuestionTreeRepository;

    @Mock
    private OutcomeRepository outcomeRepository;

    @Mock
    private SpecialCaseRepository specialCaseRepository;

    @InjectMocks
    private WBSQuestionTreeService wbsQuestionTreeService;

    @Test
    void getQuestions_buildsDtoWithLinksOutcomesAndSpecialCases() {

//        GIVEN
        Long categoryId = 1L;
        Question yesNextQuestion = new Question();

        yesNextQuestion.setId(2L);
        Question noNextQuestion = new Question();

        noNextQuestion.setId(3L);
        Outcome yesOutcome = new Outcome();

        yesOutcome.setId(10L);
        yesOutcome.setDefaultExplanation("Yes outcome explanation");
        Outcome noOutcome = new Outcome();

        noOutcome.setId(20L);
        noOutcome.setDefaultExplanation("No outcome explanation");
        Question rootQuestion = new Question();

        rootQuestion.setId(1L);
        rootQuestion.setText("Root question?");

        rootQuestion.setYesNextQuestion(yesNextQuestion);
        rootQuestion.setNoNextQuestion(noNextQuestion);
        rootQuestion.setYesOutcome(yesOutcome);
        rootQuestion.setNoOutcome(noOutcome);
        List<Question> storedQuestions = new ArrayList<>();
        storedQuestions.add(rootQuestion);

//        WHEN
        when(wbsQuestionTreeRepository.findByCategoryId(categoryId)).thenReturn(storedQuestions);
        when(outcomeRepository.findById(10L)).thenReturn(Optional.of(yesOutcome));
        when(outcomeRepository.findById(20L)).thenReturn(Optional.of(noOutcome));

        SpecialCase yesFirstSpecialCase = new SpecialCase();
        yesFirstSpecialCase.setUpdatedExplanation("Yes special case 1");

        SpecialCase yesSecondSpecialCase = new SpecialCase();
        yesSecondSpecialCase.setUpdatedExplanation("Yes special case 2");

        List<SpecialCase> yesSpecialCases = new ArrayList<>();
        yesSpecialCases.add(yesFirstSpecialCase);
        yesSpecialCases.add(yesSecondSpecialCase);

        when(specialCaseRepository.findByOutcomeId(10L)).thenReturn(yesSpecialCases);

        SpecialCase noSpecialCase = new SpecialCase();
        noSpecialCase.setUpdatedExplanation("No special case 1");

        List<SpecialCase> noSpecialCases = new ArrayList<>();
        noSpecialCases.add(noSpecialCase);

        when(specialCaseRepository.findByOutcomeId(20L)).thenReturn(noSpecialCases);

        List<WBSQuestionTreeDTO> result = wbsQuestionTreeService.getQuestions(categoryId);

//        THEN
        assertNotNull(result);
        assertEquals(1, result.size());

        WBSQuestionTreeDTO dto = result.get(0);
        assertEquals(1L, dto.getQuestionId());
        assertEquals("Root question?", dto.getQuestionText());
        assertEquals(2L, dto.getYesNextQuestionId());
        assertEquals(3L, dto.getNoNextQuestionId());
        assertEquals(10L, dto.getYesOutcomeId());
        assertEquals(20L, dto.getNoOutcomeId());
        assertEquals("Yes outcome explanation", dto.getYesOutcomeText());
        assertEquals("No outcome explanation", dto.getNoOutcomeText());

        List<String> yesSpecialTexts = dto.getYesSpecialCaseText();
        assertEquals(2, yesSpecialTexts.size());
        assertTrue(yesSpecialTexts.contains("Yes special case 1"));
        assertTrue(yesSpecialTexts.contains("Yes special case 2"));

        List<String> noSpecialTexts = dto.getNoSpecialCaseText();
        assertEquals(1, noSpecialTexts.size());
        assertEquals("No special case 1", noSpecialTexts.get(0));

        verify(wbsQuestionTreeRepository).findByCategoryId(categoryId);
        verify(outcomeRepository).findById(10L);
        verify(outcomeRepository).findById(20L);
        verify(specialCaseRepository).findByOutcomeId(10L);
        verify(specialCaseRepository).findByOutcomeId(20L);
    }

    @Test
    void getQuestions_withNoQuestionsReturnsEmptyList() {

//        GIVEN
        Long categoryId = 2L;

//        WHEN
        when(wbsQuestionTreeRepository.findByCategoryId(categoryId)).thenReturn(Collections.emptyList());
        List<WBSQuestionTreeDTO> result = wbsQuestionTreeService.getQuestions(categoryId);

//        THEN
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(wbsQuestionTreeRepository).findByCategoryId(categoryId);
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
        String name = wbsQuestionTreeService.findCategoryNameById(categoryId);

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
                () -> wbsQuestionTreeService.findCategoryNameById(categoryId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Category not found"));
        verify(categoryRepository).findById(categoryId);
    }

    @Test
    void buildMermaidString_buildsFlowchartWithNodesEdgesAndClicks() {

//        GIVEN
        Long categoryId = 5L;

        List<String> yesSpecialCasesQuestionOne = new ArrayList<>();
        yesSpecialCasesQuestionOne.add("Yes special case 1");

        List<String> noSpecialCasesQuestionTwo = new ArrayList<>();
        noSpecialCasesQuestionTwo.add("No special case 1");

        WBSQuestionTreeDTO firstQuestionDto = new WBSQuestionTreeDTO(
                1L,
                "First question?",
                2L,
                null,
                "Yes outcome text",
                null,
                10L,
                null,
                yesSpecialCasesQuestionOne,
                new ArrayList<>()
        );

        WBSQuestionTreeDTO secondQuestionDto = new WBSQuestionTreeDTO(
                2L,
                "Second question?",
                null,
                null,
                null,
                "No outcome text",
                null,
                20L,
                new ArrayList<>(),
                noSpecialCasesQuestionTwo
        );

        List<WBSQuestionTreeDTO> questions = new ArrayList<>();
        questions.add(firstQuestionDto);
        questions.add(secondQuestionDto);

//        WHEN
        String mermaid = wbsQuestionTreeService.buildMermaidString(categoryId, questions);

//        THEN
        assertNotNull(mermaid);
        assertTrue(mermaid.contains("flowchart TD"));
        assertTrue(mermaid.contains("Q1{\"First question?\"}"));
        assertTrue(mermaid.contains("Q2{\"Second question?\"}"));

        assertTrue(mermaid.contains("O10([\"Yes outcome text\"])"));
        assertTrue(mermaid.contains("O20([\"No outcome text\"])"));

        assertTrue(mermaid.contains("click Q1 \"/wbs/5/questions/1/edit\" \"Edit question 1\""));
        assertTrue(mermaid.contains("click Q2 \"/wbs/5/questions/2/edit\" \"Edit question 2\""));

        assertTrue(mermaid.contains("Q1 -->|Yes| Q2"));
        assertTrue(mermaid.contains("Q1 -->|Yes| O10"));
        assertTrue(mermaid.contains("Q2 -->|No| O20"));

        assertTrue(mermaid.contains("S1([\"Yes special case 1\"])"));
        assertTrue(mermaid.contains("S2([\"No special case 1\"])"));

        assertTrue(mermaid.contains("Q1 -->|\"Yes (Special Case)\"| S1"));
        assertTrue(mermaid.contains("Q2 -->|\"No (Special Case)\"| S2"));

        assertTrue(mermaid.contains("click S1 \"/wbs/special-cases/10\" \"View special cases for outcome 10\""));
        assertTrue(mermaid.contains("click S2 \"/wbs/special-cases/20\" \"View special cases for outcome 20\""));
    }
}
