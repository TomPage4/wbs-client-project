package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubmissionAnswerRepository extends JpaRepository<SubmissionAnswer, Long> {

    List<SubmissionAnswer> findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(Long submissionId);

    @Query("""
        SELECT sa FROM SubmissionAnswer sa
        WHERE sa.questionnaireSubmission.id = :submissionId
        ORDER BY sa.answerOrder DESC
    """)
    Optional<SubmissionAnswer> findLastAnswer(Long submissionId);
}


