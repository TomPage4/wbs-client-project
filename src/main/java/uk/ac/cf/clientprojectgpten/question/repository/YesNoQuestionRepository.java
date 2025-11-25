package uk.ac.cf.clientprojectgpten.question.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.question.model.Question;

import java.util.Optional;

/**
 * Custom repository for the Yes/No questionnaire flow.
 * Uses Spring Data JPA (parameterised queries).
 */
public interface YesNoQuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Find the designated starting question for a category.
     */
    Optional<Question> findByCategoryAndIsStartTrue(Category category);
}
