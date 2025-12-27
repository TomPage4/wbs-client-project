package uk.ac.cf.clientprojectgpten.specialcase.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSNewEditSpecialCaseServiceTest {

    @Mock
    SpecialCaseRepository specialCaseRepository;

    @Mock
    OutcomeRepository outcomeRepository;

    @Mock
    WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @Mock
    QuestionRepository questionRepository;

    @InjectMocks
    WBSNewEditSpecialCaseService service;

    @Test
    void givenValidFormAndRoute_whenSaveSpecialCase_thenSpecialCaseSavedWithConditions() {
        // GIVEN
        Long outcomeId = 10L;
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setOutcome(outcome);
        formSpecialCase.setUpdatedExplanation("Override explanation");
        formSpecialCase.setComplexityOverride(null);

        Question question1 = new Question();
        question1.setId(1L);
        Question question2 = new Question();
        question2.setId(2L);

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setQuestionIds(List.of(1L, 2L));
        route.setExpectedAnswers(List.of(Boolean.TRUE, Boolean.FALSE));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setRoutes(List.of(route));

        when(outcomeRepository.findById(outcomeId)).thenReturn(Optional.of(outcome));
        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question1));
        when(questionRepository.findById(2L)).thenReturn(Optional.of(question2));

        when(specialCaseRepository.save(any(SpecialCase.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        SpecialCase result = service.saveSpecialCase(formSpecialCase, 0);

        // THEN
        ArgumentCaptor<SpecialCase> specialCaseCaptor = ArgumentCaptor.forClass(SpecialCase.class);
        verify(specialCaseRepository).save(specialCaseCaptor.capture());
        SpecialCase saved = specialCaseCaptor.getValue();

        assertSame(outcome, saved.getOutcome());
        assertEquals("Override explanation", saved.getUpdatedExplanation());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertEquals(saved.getCreatedAt(), saved.getUpdatedAt(), "Created and updated timestamps should match on create");

        List<SpecialCaseCondition> conditions = saved.getConditions();
        assertEquals(2, conditions.size());
        assertSame(saved, conditions.get(0).getSpecialCase());
        assertSame(question1, conditions.get(0).getQuestion());
        assertTrue(conditions.get(0).isExpectedAnswer());

        assertSame(question2, conditions.get(1).getQuestion());
        assertFalse(conditions.get(1).isExpectedAnswer());

        assertSame(saved, result);
    }

    @Test
    void givenMissingOutcome_whenSaveSpecialCase_thenThrowsIllegalArgumentException() {
        // GIVEN
        Long missingOutcomeId = 999L;
        Outcome outcomeRef = new Outcome();
        outcomeRef.setId(missingOutcomeId);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setOutcome(outcomeRef);

        when(outcomeRepository.findById(missingOutcomeId)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.saveSpecialCase(formSpecialCase, 0)
        );
        assertTrue(ex.getMessage().contains("Outcome not found"));
    }

    @Test
    void givenInvalidRouteIndex_whenSaveSpecialCase_thenThrowsIllegalArgumentException() {
        // GIVEN
        Long outcomeId = 10L;
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setOutcome(outcome);

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setRoutes(List.of(new WBSQuestionRouteViewDTO()));

        when(outcomeRepository.findById(outcomeId)).thenReturn(Optional.of(outcome));
        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.saveSpecialCase(formSpecialCase, 1)
        );
        assertTrue(ex.getMessage().contains("Invalid route index"));
    }

    @Test
    void givenMismatchedQuestionsAndAnswers_whenSaveSpecialCase_thenThrowsIllegalStateException() {
        // GIVEN
        Long outcomeId = 10L;
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setOutcome(outcome);

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setQuestionIds(List.of(1L));
        route.setExpectedAnswers(List.of(true, false));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setRoutes(List.of(route));

        when(outcomeRepository.findById(outcomeId)).thenReturn(Optional.of(outcome));
        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);

        // WHEN / THEN
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.saveSpecialCase(formSpecialCase, 0)
        );
        assertTrue(exception.getMessage().contains("Route questions/answers are not properly initialised"));
    }

    @Test
    void givenMissingQuestion_whenSaveSpecialCase_thenThrowsIllegalArgumentException() {
        // GIVEN
        Long outcomeId = 10L;
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setOutcome(outcome);

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setQuestionIds(List.of(1L));
        route.setExpectedAnswers(List.of(Boolean.TRUE));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setRoutes(List.of(route));

        when(outcomeRepository.findById(outcomeId)).thenReturn(Optional.of(outcome));
        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);
        when(questionRepository.findById(1L)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.saveSpecialCase(formSpecialCase, 0)
        );
        assertTrue(ex.getMessage().contains("Question not found"));
    }

    @Test
    void givenSpecialCaseExists_whenFindById_thenReturnsSpecialCase() {
        // GIVEN
        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(5L);
        when(specialCaseRepository.findById(5L)).thenReturn(Optional.of(specialCase));

        // WHEN
        SpecialCase result = service.findById(5L);

        // THEN
        assertSame(specialCase, result);
    }

    @Test
    void givenSpecialCaseMissing_whenFindById_thenThrowsIllegalArgumentException() {
        // GIVEN
        when(specialCaseRepository.findById(5L)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.findById(5L)
        );
        assertTrue(ex.getMessage().contains("Special case not found"));
    }

    @Test
    void givenExistingSpecialCase_whenUpdateSpecialCase_thenFieldsUpdatedAndSaved() {
        // GIVEN
        Long id = 7L;

        SpecialCase existing = new SpecialCase();
        existing.setId(id);
        existing.setUpdatedExplanation("old");
        existing.setComplexityOverride(null);
        existing.setUpdatedAt(null);

        SpecialCase formSpecialCase = new SpecialCase();
        formSpecialCase.setUpdatedExplanation("new explanation");
        formSpecialCase.setComplexityOverride(null);

        when(specialCaseRepository.findById(id)).thenReturn(Optional.of(existing));
        when(specialCaseRepository.save(any(SpecialCase.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        SpecialCase result = service.updateSpecialCase(id, formSpecialCase);

        // THEN
        ArgumentCaptor<SpecialCase> captor = ArgumentCaptor.forClass(SpecialCase.class);
        verify(specialCaseRepository).save(captor.capture());
        SpecialCase saved = captor.getValue();

        assertEquals("new explanation", saved.getUpdatedExplanation());
        assertNotNull(saved.getUpdatedAt());
        assertSame(saved, result);
    }

    @Test
    void givenMissingSpecialCase_whenUpdateSpecialCase_thenThrowsIllegalArgumentException() {
        // GIVEN
        when(specialCaseRepository.findById(7L)).thenReturn(Optional.empty());

        SpecialCase formSpecialCase = new SpecialCase();

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.updateSpecialCase(7L, formSpecialCase)
        );
        assertTrue(ex.getMessage().contains("Special case not found"));
    }

    @Test
    void givenExistingSpecialCase_whenDeleteAndReturnOutcomeId_thenDeletesAndReturnsOutcomeId() {
        // GIVEN
        Long id = 3L;
        Long outcomeId = 99L;

        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase existing = new SpecialCase();
        existing.setId(id);
        existing.setOutcome(outcome);

        when(specialCaseRepository.findById(id)).thenReturn(Optional.of(existing));

        // WHEN
        Long returnedOutcomeId = service.deleteAndReturnOutcomeId(id);

        // THEN
        assertEquals(outcomeId, returnedOutcomeId);
        verify(specialCaseRepository).delete(existing);
    }

    @Test
    void givenMissingSpecialCase_whenDeleteAndReturnOutcomeId_thenThrowsIllegalArgumentException() {
        // GIVEN
        when(specialCaseRepository.findById(3L)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteAndReturnOutcomeId(3L)
        );
        assertTrue(ex.getMessage().contains("Special case not found"));
    }

    @Test
    void givenValidOutcomeIdAndRouteIndex_whenGetSpecialCaseDetail_thenReturnsDetail() {
        // GIVEN
        Long outcomeId = 10L;
        int routeIndex = 0;

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setQuestions(List.of("Q1"));
        route.setExpectedAnswers(List.of(Boolean.TRUE));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setCategoryName("ABO Grouping");
        detail.setRoutes(List.of(route));

        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);

        // WHEN
        WBSSpecialCaseDetailDTO result = service.getSpecialCaseDetail(outcomeId, routeIndex);

        // THEN
        assertSame(detail, result);
    }

    @Test
    void givenInvalidRouteIndex_whenGetSpecialCaseDetail_thenThrowsIllegalArgumentException() {
        // GIVEN
        Long outcomeId = 10L;
        int routeIndex = 1;

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setRoutes(List.of(route));

        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.getSpecialCaseDetail(outcomeId, routeIndex)
        );
        assertTrue(ex.getMessage().contains("Invalid route index"));
    }

    @Test
    void givenExistingSpecialCase_whenFindByIdValidated_thenReturnsSpecialCase() {
        // GIVEN
        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(5L);

        when(specialCaseRepository.findById(5L)).thenReturn(Optional.of(specialCase));

        // WHEN
        SpecialCase result = service.findByIdValidated(5L);

        // THEN
        assertSame(specialCase, result);
    }

    @Test
    void givenMissingSpecialCase_whenFindByIdValidated_thenThrowsIllegalArgumentException() {
        // GIVEN
        when(specialCaseRepository.findById(5L)).thenReturn(Optional.empty());

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.findByIdValidated(5L)
        );
        assertTrue(ex.getMessage().contains("Special case not found"));
    }
}
