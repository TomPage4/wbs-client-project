package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;

import java.util.List;
import java.util.Optional;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, Long> {

    List<QuestionnaireSubmission> findBySubmissionStatus(SubmissionStatus status);

    Optional<QuestionnaireSubmission> findFirstByUser_IdAndSubmissionStatusOrderByCreatedAtDesc(Long userId, SubmissionStatus status);

    Optional<QuestionnaireSubmission> findFirstByUser_IdAndSubmissionStatusAndIsEducationOrderByCreatedAtDesc(
            Long userId,
            SubmissionStatus status,
            boolean isEducation
    );

    List<QuestionnaireSubmission> findBySubmissionStatusAndHospital(
            SubmissionStatus status,
            Hospital hospital
    );

}