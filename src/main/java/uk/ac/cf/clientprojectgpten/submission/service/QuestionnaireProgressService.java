package uk.ac.cf.clientprojectgpten.submission.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.YesNoSubmissionRepository;

import java.time.LocalDateTime;

@Service
public class QuestionnaireProgressService {

    private final YesNoSubmissionRepository submissionRepository;

    public QuestionnaireProgressService(YesNoSubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    /**
     * Save current progress for a submission owned by the given user.
     *  Ensures the submission belongs to the logged-in user
     *  Keeps the case IN_PROGRESS
     * Updates the updatedAt timestamp
     */
    @Transactional
    public void saveAndExit(Long submissionId, String userEmail) {
        QuestionnaireSubmission submission = submissionRepository
                .findByIdAndUser_Email(submissionId, userEmail)
                .orElseThrow(() -> new AccessDeniedException("Submission not found for current user"));

        // Keep status as in-progress (explicitly set for clarity)
        submission.setSubmissionStatus(SubmissionStatus.IN_PROGRESS);
        submission.setUpdatedAt(LocalDateTime.now());

        submissionRepository.save(submission);
    }
}
