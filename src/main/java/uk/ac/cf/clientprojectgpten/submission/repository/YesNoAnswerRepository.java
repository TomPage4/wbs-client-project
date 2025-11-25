package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;

import java.util.List;

/**
 * Repository for individual answers in a questionnaire submission.
 */
public interface YesNoAnswerRepository extends JpaRepository<SubmissionAnswer, Long> {

    /**
     * Answers in the order they were given – useful for auditing and replaying.
     */
    List<SubmissionAnswer> findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(Long submissionId);
}
