package uk.ac.cf.clientprojectgpten.specialcase.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCaseCondition;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SpecialCaseRepositoryDataJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SpecialCaseRepository specialCaseRepository;

    @Test
    void givenTwoSpecialCasesForSameOutcome_whenFindByOutcomeId_thenReturnsBoth() {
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

        Question question = new Question();
        question.setCategory(category);
        question.setText("Do you have a valid ABO?");
        question.setStart(true);
        question.setCreatedAt(now);
        question.setUpdatedAt(now);
        entityManager.persist(question);

        SpecialCase first = new SpecialCase();
        first.setOutcome(outcome);
        first.setUpdatedExplanation("First override");
        first.setCreatedAt(now.minusDays(2));
        first.setUpdatedAt(now.minusDays(2));

        SpecialCaseCondition category1 = new SpecialCaseCondition();
        category1.setSpecialCase(first);
        category1.setQuestion(question);
        category1.setExpectedAnswer(true);
        first.setConditions(List.of(category1));

        specialCaseRepository.save(first);

        SpecialCase second = new SpecialCase();
        second.setOutcome(outcome);
        second.setUpdatedExplanation("Second override");
        second.setCreatedAt(now.minusDays(1));
        second.setUpdatedAt(now.minusDays(1));

        SpecialCaseCondition category2 = new SpecialCaseCondition();
        category2.setSpecialCase(second);
        category2.setQuestion(question);
        category2.setExpectedAnswer(false);
        second.setConditions(List.of(category2));

        specialCaseRepository.save(second);

        // WHEN
        List<SpecialCase> result = specialCaseRepository.findByOutcomeId(outcome.getId());

        // THEN
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(SpecialCase::getUpdatedExplanation)
                .contains("First override", "Second override");
    }

    @Test
    void givenSpecialCasesWithDifferentUpdatedAt_whenFindFirstByOutcomeIdOrderByUpdatedAtDesc_thenReturnsLatest() {
        // GIVEN
        LocalDateTime now = LocalDateTime.now();

        Category category = new Category();
        category.setName("Rh Grouping");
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

        Question question = new Question();
        question.setCategory(category);
        question.setText("Has patient been transfused?");
        question.setStart(true);
        question.setCreatedAt(now);
        question.setUpdatedAt(now);
        entityManager.persist(question);

        SpecialCase older = new SpecialCase();
        older.setOutcome(outcome);
        older.setUpdatedExplanation("Older");
        older.setCreatedAt(now.minusDays(2));
        older.setUpdatedAt(now.minusDays(2));

        SpecialCaseCondition category1 = new SpecialCaseCondition();
        category1.setSpecialCase(older);
        category1.setQuestion(question);
        category1.setExpectedAnswer(true);
        older.setConditions(List.of(category1));

        specialCaseRepository.save(older);

        SpecialCase newer = new SpecialCase();
        newer.setOutcome(outcome);
        newer.setUpdatedExplanation("Newer");
        newer.setCreatedAt(now.minusDays(1));
        newer.setUpdatedAt(now.minusDays(1));

        SpecialCaseCondition category2 = new SpecialCaseCondition();
        category2.setSpecialCase(newer);
        category2.setQuestion(question);
        category2.setExpectedAnswer(false);
        newer.setConditions(List.of(category2));

        specialCaseRepository.save(newer);

        // WHEN
        SpecialCase result = specialCaseRepository.findFirstByOutcomeIdOrderByUpdatedAtDesc(outcome.getId());

        // THEN
        assertThat(result).isNotNull();
        assertThat(result.getUpdatedExplanation()).isEqualTo("Newer");
    }
}