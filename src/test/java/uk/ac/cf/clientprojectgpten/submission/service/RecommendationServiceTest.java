package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private SubmissionAnswerRepository submissionAnswerRepository;

    @Mock
    private SpecialCaseRepository specialCaseRepository;

    @Mock
    private OutcomeRepository outcomeRepository;

    @Test
    void createRecommendation_returnsSpecialCaseRecommendationWhenConditionsMatch() {

//        GIVEN
        Long submissionId = 100L;
        Long outcomeId = 50L;

        SubmissionAnswer firstAnswer = new SubmissionAnswer();
        Question firstQuestion = new Question();
        firstQuestion.setId(1L);
        firstQuestion.setText("First question?");
        firstAnswer.setQuestion(firstQuestion);
        firstAnswer.setAnswer(true);

        SubmissionAnswer secondAnswer = new SubmissionAnswer();
        Question secondQuestion = new Question();
        secondQuestion.setId(2L);
        secondQuestion.setText("Second question?");
        secondAnswer.setQuestion(secondQuestion);
        secondAnswer.setAnswer(false);

        List<SubmissionAnswer> answers = new ArrayList<>();
        answers.add(firstAnswer);
        answers.add(secondAnswer);

        when(submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId))
                .thenReturn(answers);

        Outcome baseOutcome = new Outcome();
        baseOutcome.setId(outcomeId);
        baseOutcome.setComplexity(Complexity.NON_COMPLEX);
        baseOutcome.setDefaultExplanation("Base explanation");

        SpecialCaseCondition firstCondition = new SpecialCaseCondition();
        firstCondition.setQuestion(firstQuestion);
        firstCondition.setExpectedAnswer(true);

        SpecialCaseCondition secondCondition = new SpecialCaseCondition();
        secondCondition.setQuestion(secondQuestion);
        secondCondition.setExpectedAnswer(false);

        List<SpecialCaseCondition> conditions = new ArrayList<>();
        conditions.add(firstCondition);
        conditions.add(secondCondition);

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(200L);
        specialCase.setOutcome(baseOutcome);
        specialCase.setComplexityOverride(Complexity.COMPLEX);
        specialCase.setUpdatedExplanation("Override explanation");
        specialCase.setConditions(conditions);

//        WHEN
        when(specialCaseRepository.findByOutcomeId(outcomeId))
                .thenReturn(Collections.singletonList(specialCase));

        RecommendationService recommendationService = new RecommendationService(
                submissionAnswerRepository,
                specialCaseRepository,
                outcomeRepository
        );

        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

//        THEN
        assertNotNull(result);
        assertEquals(submissionId, result.getSubmissionId());
        assertEquals(baseOutcome.getId(), result.getOutcomeId());
        assertTrue(result.isComplex());
        assertEquals("Override explanation", result.getExplanation());
        assertEquals(specialCase.getId(), result.getSpecialCaseId());

        verify(submissionAnswerRepository).findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);
        verify(specialCaseRepository).findByOutcomeId(outcomeId);
        verifyNoInteractions(outcomeRepository);
    }

    @Test
    void createRecommendation_fallsBackToOutcomeWhenNoSpecialCaseMatches() {

//        GIVEN
        Long submissionId = 101L;
        Long outcomeId = 60L;

        when(submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId))
                .thenReturn(Collections.emptyList());

        when(specialCaseRepository.findByOutcomeId(outcomeId))
                .thenReturn(Collections.emptyList());

        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);
        outcome.setComplexity(Complexity.COMPLEX);
        outcome.setDefaultExplanation("Default explanation");

//        WHEN
        when(outcomeRepository.findById(outcomeId)).thenReturn(Optional.of(outcome));

        RecommendationService recommendationService = new RecommendationService(
                submissionAnswerRepository,
                specialCaseRepository,
                outcomeRepository
        );

        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

//        THEN
        assertNotNull(result);
        assertEquals(submissionId, result.getSubmissionId());
        assertEquals(outcomeId, result.getOutcomeId());
        assertTrue(result.isComplex());
        assertEquals("Default explanation", result.getExplanation());
        assertNull(result.getSpecialCaseId());

        verify(submissionAnswerRepository).findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId);
        verify(specialCaseRepository).findByOutcomeId(outcomeId);
        verify(outcomeRepository).findById(outcomeId);
    }
}
