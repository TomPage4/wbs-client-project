package uk.ac.cf.clientprojectgpten.question.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.question.model.Question;

import java.util.List;

public interface WBSViewQuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCategoryId(Long categoryId);
}
