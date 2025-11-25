package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;

/**
 * Repository for questionnaire submissions in the Yes/No flow.
 */
public interface YesNoSubmissionRepository extends JpaRepository<QuestionnaireSubmission, Long> {
}
