package uk.ac.cf.clientprojectgpten.specialcase.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WBSFindSpecialCaseServiceTest {


    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private OutcomeRepository outcomeRepository;

    @Mock
    private SpecialCaseRepository specialCaseRepository;

    @InjectMocks
    private WBSFindSpecialCaseService service;

    @Test
    void givenSinglePathToOutcome_whenFindingOutcomesWithMultiplePaths_thenNoSpecialCasesReturned() {
        // Given
        Category category = new Category();
        category.setId(1L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(10L);
        outcome.setCategory(category);

        Question start = new Question();
        start.setId(1L);
        start.setStart(true);
        start.setYesOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Collections.singletonList(start));

        // When
        List<WBSSpecialCaseDTO> result = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                null
        );

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void givenTwoDifferentPathsToSameOutcome_whenFindingOutcomesWithMultiplePaths_thenOutcomeIsReturnedWithoutSpecialCase() {
        // Given
        Category category = new Category();
        category.setId(1L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(20L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);

        Question question2 = new Question();
        question2.setId(2L);
        question2.setStart(false);

        question1.setYesNextQuestion(question2);
        question2.setYesOutcome(outcome);

        Question question3 = new Question();
        question3.setId(3L);
        question3.setStart(true);
        question3.setNoOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Arrays.asList(question1, question3));

        when(outcomeRepository.findById(20L))
                .thenReturn(Optional.of(outcome));

        when(specialCaseRepository.existsByOutcomeId(20L))
                .thenReturn(false);

        // When
        List<WBSSpecialCaseDTO> result = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                null
        );

        // Then
        assertThat(result).hasSize(1);

        WBSSpecialCaseDTO dto = result.get(0);
        assertThat(dto.getOutcomeId()).isEqualTo(20L);
        assertThat(dto.getCategory()).isEqualTo("ABO Grouping");
        assertThat(dto.getSpecialCaseActive()).isFalse();
        assertThat(dto.getLastUpdated()).isNull();
    }

    @Test
    void givenMultiplePathsAndExistingSpecialCase_whenFindingOutcomesWithMultiplePaths_thenOutcomeHasActiveFlagAndLastUpdated() {
        // Given
        Category category = new Category();
        category.setId(2L);
        category.setName("Rh Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(30L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);
        question1.setYesOutcome(outcome);

        Question question2 = new Question();
        question2.setId(2L);
        question2.setStart(true);
        question2.setNoOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Arrays.asList(question1, question2));

        when(outcomeRepository.findById(30L))
                .thenReturn(Optional.of(outcome));

        LocalDateTime updatedTime = LocalDateTime.of(2025, 1, 1, 12, 0);

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(100L);
        specialCase.setOutcome(outcome);
        specialCase.setUpdatedAt(updatedTime);

        when(specialCaseRepository.existsByOutcomeId(30L))
                .thenReturn(true);

        when(specialCaseRepository.findFirstByOutcomeIdOrderByUpdatedAtDesc(30L))
                .thenReturn(specialCase);

        // When
        List<WBSSpecialCaseDTO> result = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                null
        );

        // Then
        assertThat(result).hasSize(1);

        WBSSpecialCaseDTO dto = result.get(0);
        assertThat(dto.getOutcomeId()).isEqualTo(30L);
        assertThat(dto.getCategory()).isEqualTo("Rh Grouping");
        assertThat(dto.getSpecialCaseActive()).isTrue();
        assertThat(dto.getLastUpdated()).isEqualTo(updatedTime.toString());
    }

    @Test
    void givenOutcomeWithSpecialCase_whenFilteringByActiveTrue_thenOutcomeIsReturned() {
        // Given
        Category category = new Category();
        category.setId(3L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(40L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);
        question1.setYesOutcome(outcome);

        Question question2 = new Question();
        question2.setId(2L);
        question2.setStart(true);
        question2.setNoOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Arrays.asList(question1, question2));

        when(outcomeRepository.findById(40L))
                .thenReturn(Optional.of(outcome));

        when(specialCaseRepository.existsByOutcomeId(40L))
                .thenReturn(true);

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(200L);
        specialCase.setOutcome(outcome);
        specialCase.setUpdatedAt(LocalDateTime.now());

        when(specialCaseRepository.findFirstByOutcomeIdOrderByUpdatedAtDesc(40L))
                .thenReturn(specialCase);

        // When
        List<WBSSpecialCaseDTO> activeOnly = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                Collections.singletonList("true")
        );

        // Then
        assertThat(activeOnly).hasSize(1);
        assertThat(activeOnly.get(0).getOutcomeId()).isEqualTo(40L);
        assertThat(activeOnly.get(0).getSpecialCaseActive()).isTrue();

        // When
        List<WBSSpecialCaseDTO> inactiveOnly = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                Collections.singletonList("false")
        );

        // Then
        assertThat(inactiveOnly).isEmpty();
    }

    @Test
    void givenOutcomeWithoutSpecialCase_whenFilteringByActiveFalse_thenOutcomeIsReturned() {
        // Given
        Category category = new Category();
        category.setId(4L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(50L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);
        question1.setYesOutcome(outcome);

        Question question2 = new Question();
        question1.setId(2L);
        question1.setStart(true);
        question1.setNoOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Arrays.asList(question1, question1));

        when(outcomeRepository.findById(50L))
                .thenReturn(Optional.of(outcome));

        when(specialCaseRepository.existsByOutcomeId(50L))
                .thenReturn(false);

        // When
        List<WBSSpecialCaseDTO> inactiveOnly = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                Collections.singletonList("false")
        );

        // Then
        assertThat(inactiveOnly).hasSize(1);
        assertThat(inactiveOnly.get(0).getOutcomeId()).isEqualTo(50L);
        assertThat(inactiveOnly.get(0).getSpecialCaseActive()).isFalse();

        // When
        List<WBSSpecialCaseDTO> activeOnly = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                null,
                Collections.singletonList("true")
        );

        // Then
        assertThat(activeOnly).isEmpty();
    }

    @Test
    void givenOutcomeWithCategory_whenFilteringByCategory_thenOutcomeIsReturnedOrFilteredOut() {
        // Given
        Category category = new Category();
        category.setId(5L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(60L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);
        question1.setYesOutcome(outcome);

        Question question2 = new Question();
        question2.setId(2L);
        question2.setStart(true);
        question2.setNoOutcome(outcome);

        when(questionRepository.findByIsStartTrue())
                .thenReturn(Arrays.asList(question1, question2));

        when(outcomeRepository.findById(60L))
                .thenReturn(Optional.of(outcome));

        when(specialCaseRepository.existsByOutcomeId(60L))
                .thenReturn(false);

        // When
        List<WBSSpecialCaseDTO> matchingCategory = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                Collections.singletonList("ABO Grouping"),
                null
        );

        // Then
        assertThat(matchingCategory).hasSize(1);
        assertThat(matchingCategory.get(0).getOutcomeId()).isEqualTo(60L);
        assertThat(matchingCategory.get(0).getCategory()).isEqualTo("ABO Grouping");

        // When
        List<WBSSpecialCaseDTO> nonMatchingCategory = service.findOutcomesWithMultiplePaths(
                "id",
                "asc",
                Collections.singletonList("Rh Grouping"),
                null
        );

        // Then
        assertThat(nonMatchingCategory).isEmpty();
    }
}
