package uk.ac.cf.clientprojectgpten.specialcase.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.QuestionRepository;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;
import uk.ac.cf.clientprojectgpten.specialcase.repository.SpecialCaseRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class WBSSpecialCaseDetailsServiceSpringBootTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private SpecialCaseRepository specialCaseRepository;

    @Test
    void givenExistingSpecialCase_whenGetSpecialCaseDetail_thenMatchingRouteHasEditAction() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();

        Category category = new Category();
        category.setName("ABO Grouping");
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        entityManager.persist(category);

        Outcome outcome = new Outcome();
        outcome.setCategory(category);
        outcome.setDefaultExplanation("Default");
        outcome.setComplexity(Complexity.COMPLEX);
        outcome.setCreatedAt(now);
        outcome.setUpdatedAt(now);
        entityManager.persist(outcome);

        Question start = new Question();
        start.setCategory(category);
        start.setText("Do you have a valid ABO?");
        start.setStart(true);
        start.setCreatedAt(now);
        start.setUpdatedAt(now);

        Question question2 = new Question();
        question2.setCategory(category);
        question2.setText("Has patient been transfused in last 3 months?");
        question2.setStart(false);
        question2.setCreatedAt(now);
        question2.setUpdatedAt(now);
        question2.setYesOutcome(outcome);

        start.setYesNextQuestion(question2);

        questionRepository.save(start);
        questionRepository.save(question2);

        SpecialCase specialCase = new SpecialCase();
        specialCase.setOutcome(outcome);
        specialCase.setUpdatedExplanation("Override explanation");
        specialCase.setCreatedAt(now);
        specialCase.setUpdatedAt(now);

        SpecialCaseCondition condition1 = new SpecialCaseCondition();
        condition1.setSpecialCase(specialCase);
        condition1.setQuestion(start);
        condition1.setExpectedAnswer(true);

        SpecialCaseCondition condition2 = new SpecialCaseCondition();
        condition2.setSpecialCase(specialCase);
        condition2.setQuestion(question2);
        condition2.setExpectedAnswer(true);

        specialCase.setConditions(List.of(condition1, condition2));
        specialCaseRepository.save(specialCase);

        // WHEN
        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcome.getId());

        // THEN
        assertThat(detail.getOutcomeId()).isEqualTo(outcome.getId());
        assertThat(detail.getCategoryName()).isEqualTo("ABO Grouping");
        assertThat(detail.getRoutes()).isNotEmpty();

        boolean hasEdit = detail.getRoutes().stream()
                .anyMatch(r -> r.isHasSpecialCase()
                        && "EDIT".equals(r.getAction())
                        && specialCase.getId().equals(r.getSpecialCaseId()));

        assertThat(hasEdit).isTrue();
    }
}
