package uk.ac.cf.clientprojectgpten.specialcase.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.outcome.repository.OutcomeRepository;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WBSSpecialCaseDetailsServiceTest {

    @Mock
    private OutcomeRepository outcomeRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private SpecialCaseRepository specialCaseRepository;

    @InjectMocks
    private WBSSpecialCaseDetailsService service;

    @Test
    void givenTwoPathsToOutcomeAndNoSpecialCases_whenGetOutcomeDetail_thenBothPathsHaveCreateAction() {
        // Given
        Category category = new Category();
        category.setId(1L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(100L);
        outcome.setCategory(category);

        Question question1 = new Question();
        question1.setId(1L);
        question1.setStart(true);
        question1.setText("Do you have a valid ABO?");

        Question question2 = new Question();
        question2.setId(2L);
        question2.setStart(false);
        question2.setText("Has patient been transfused in last 3 months?");

        Question question3 = new Question();
        question3.setId(3L);
        question3.setStart(false);
        question3.setText("Is the dual population supported by the transfusion information?");

        question1.setYesNextQuestion(question2);
        question2.setYesOutcome(outcome);

        question1.setNoNextQuestion(question3);
        question3.setNoOutcome(outcome);

        when(outcomeRepository.findById(100L))
                .thenReturn(Optional.of(outcome));

        when(questionRepository.findFirstByCategoryIdAndIsStartTrue(1L))
                .thenReturn(question1);

        when(specialCaseRepository.findByOutcomeId(100L))
                .thenReturn(Collections.emptyList());

        // When
        WBSSpecialCaseDetailDTO detail = service.getSpecialCaseDetail(100L);

        // Then
        assertThat(detail.getOutcomeId()).isEqualTo(100L);
        assertThat(detail.getCategoryName()).isEqualTo("ABO Grouping");
        assertThat(detail.getRoutes()).hasSize(2);

        WBSQuestionRouteViewDTO path1 = detail.getRoutes().get(0);
        WBSQuestionRouteViewDTO path2 = detail.getRoutes().get(1);

        assertThat(path1.getQuestions()).hasSize(2);
        assertThat(path1.getQuestions().get(0)).contains("Q1:", "Do you have a valid ABO?", "Yes");
        assertThat(path1.getQuestions().get(1)).contains("Q2:", "Has patient been transfused in last 3 months?", "Yes");
        assertThat(path1.getAction()).isEqualTo("CREATE");
        assertThat(path1.isHasSpecialCase()).isFalse();

        assertThat(path2.getQuestions()).hasSize(2);
        assertThat(path2.getQuestions().get(0)).contains("Q1:", "Do you have a valid ABO?", "No");
        assertThat(path2.getQuestions().get(1)).contains("Q2:", "Is the dual population supported by the transfusion information?", "No");
        assertThat(path2.getAction()).isEqualTo("CREATE");
        assertThat(path2.isHasSpecialCase()).isFalse();
    }

    @Test
    void givenNoStartQuestionForCategory_whenGetOutcomeDetail_thenThrowsIllegalStateException() {
        // Given
        Category category = new Category();
        category.setId(10L);
        category.setName("ABO Grouping");

        Outcome outcome = new Outcome();
        outcome.setId(300L);
        outcome.setCategory(category);

        when(outcomeRepository.findById(300L))
                .thenReturn(Optional.of(outcome));

        when(questionRepository.findFirstByCategoryIdAndIsStartTrue(10L))
                .thenReturn(null);

        // When / Then
        assertThrows(IllegalStateException.class, () -> service.getSpecialCaseDetail(300L));
    }
}
