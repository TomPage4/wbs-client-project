package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;

import java.util.Optional;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, Long> {
    Optional<QuestionnaireSubmission> findFirstByUser_IdAndSubmissionStatusOrderByCreatedAtDesc(Long userId, SubmissionStatus status);
}