package uk.ac.cf.clientprojectgpten.question.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.cf.clientprojectgpten.question.model.Question;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByIsStartTrue();

    Question findFirstByCategoryIdAndIsStartTrue(Long categoryId);
}
