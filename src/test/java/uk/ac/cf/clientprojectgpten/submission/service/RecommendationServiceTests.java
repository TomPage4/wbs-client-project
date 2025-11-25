package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTests {

    @Mock
    private OutcomeRepository outcomeRepository;

    @Mock
    private SpecialCaseRepository specialCaseRepository;

    @Mock
    private SubmissionAnswerRepository submissionAnswerRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    private Outcome baseOutcome;
    private Question question1;
    private Question question2;

    @BeforeEach
    void setUp() {
        baseOutcome = new Outcome();
        baseOutcome.setId(1L);
        baseOutcome.setTitle("Base outcome title");
        baseOutcome.setDefaultExplanation("Base outcome explanation");

        question1 = new Question();
        question1.setId(101L);
        question1.setText("Question 1?");

        question2 = new Question();
        question2.setId(102L);
        question2.setText("Question 2?");
    }

    @Test
    void givenMatchingAnswersAndSpecialCase_whenCreateRecommendation_thenReturnSpecialCase() {
        // Given
        Long outcomeId = 1L;
        Long submissionId = 10L;

        SubmissionAnswer answer1 = new SubmissionAnswer();
        answer1.setQuestion(question1);
        answer1.setAnswer(true);

        SubmissionAnswer answer2 = new SubmissionAnswer();
        answer2.setQuestion(question2);
        answer2.setAnswer(false);

        when(submissionAnswerRepository
                .findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId))
                .thenReturn(List.of(answer1, answer2));

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(200L);
        specialCase.setOutcome(baseOutcome);
        specialCase.setUpdatedTitle("Special case title");
        specialCase.setUpdatedExplanation("Special case explanation");

        SpecialCaseCondition condition1 = new SpecialCaseCondition();
        condition1.setSpecialCase(specialCase);
        condition1.setQuestion(question1);
        condition1.setExpectedAnswer(true);

        SpecialCaseCondition condition2 = new SpecialCaseCondition();
        condition2.setSpecialCase(specialCase);
        condition2.setQuestion(question2);
        condition2.setExpectedAnswer(false);

        specialCase.setConditions(List.of(condition1, condition2));

        when(specialCaseRepository.findByOutcomeId(outcomeId))
                .thenReturn(List.of(specialCase));

        // When
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

        // Then
        assertThat(result.getSpecialCaseId()).isEqualTo(200L);
        assertThat(result.getOutcomeId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Special case title");
        assertThat(result.getExplanation()).isEqualTo("Special case explanation");
    }

    @Test
    void givenNoSpecialCases_whenCreateRecommendation_thenFallbackToBaseOutcome() {
        // Given
        Long outcomeId = 1L;
        Long submissionId = 11L;

        when(submissionAnswerRepository
                .findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId))
                .thenReturn(List.of());

        when(specialCaseRepository.findByOutcomeId(outcomeId))
                .thenReturn(List.of());

        when(outcomeRepository.findById(outcomeId))
                .thenReturn(Optional.of(baseOutcome));

        // When
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

        // Then
        assertThat(result.getSpecialCaseId()).isNull();
        assertThat(result.getOutcomeId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Base outcome title");
        assertThat(result.getExplanation()).isEqualTo("Base outcome explanation");
    }

    @Test
    void givenPartialOrMismatchingAnswers_whenCreateRecommendation_thenFallbackToBaseOutcome() {
        // Given
        Long outcomeId = 1L;
        Long submissionId = 12L;

        SubmissionAnswer answer1 = new SubmissionAnswer();
        answer1.setQuestion(question1);
        answer1.setAnswer(true);
        
        SubmissionAnswer answer2 = new SubmissionAnswer();
        answer2.setQuestion(question2);
        answer2.setAnswer(true);

        when(submissionAnswerRepository
                .findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submissionId))
                .thenReturn(List.of(answer1, answer2));

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(201L);
        specialCase.setOutcome(baseOutcome);
        specialCase.setUpdatedTitle("Special case title");
        specialCase.setUpdatedExplanation("Special case explanation");

        SpecialCaseCondition condition1 = new SpecialCaseCondition();
        condition1.setSpecialCase(specialCase);
        condition1.setQuestion(question1);
        condition1.setExpectedAnswer(true);

        SpecialCaseCondition condition2 = new SpecialCaseCondition();
        condition2.setSpecialCase(specialCase);
        condition2.setQuestion(question2);
        condition2.setExpectedAnswer(false);

        specialCase.setConditions(List.of(condition1, condition2));

        when(specialCaseRepository.findByOutcomeId(outcomeId))
                .thenReturn(List.of(specialCase));

        when(outcomeRepository.findById(outcomeId))
                .thenReturn(Optional.of(baseOutcome));

        // When
        RecommendationResultDTO result = recommendationService.createRecommendation(outcomeId, submissionId);

        // Then
        assertThat(result.getSpecialCaseId()).isNull();
        assertThat(result.getOutcomeId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Base outcome title");
        assertThat(result.getExplanation()).isEqualTo("Base outcome explanation");
    }
}
