package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import java.util.Map;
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

    long countBySubmissionStatusAndIsEducationFalse(SubmissionStatus status);
    long countBySubmissionStatusAndIsEducationFalseAndFinalOutcome_Complexity(SubmissionStatus status, Complexity complexity);
    long countBySubmissionStatusAndIsEducationFalseAndAppliedSpecialCaseIsNotNull(SubmissionStatus status);


    @Query(value = """
        SELECT CAST(s.created_at AS DATE) as date, 
               o.complexity as type, 
               COUNT(s.id) as count
        FROM questionnaire_submission s
        JOIN outcome o ON s.final_outcome_id = o.id
        WHERE s.submission_status = 'COMPLETED'
          AND s.is_education = false
          AND (:startDate IS NULL OR s.created_at >= :startDate)
        GROUP BY CAST(s.created_at AS DATE), o.complexity
        ORDER BY date ASC
    """, nativeQuery = true)
    List<Map<String, Object>> getOutcomeTrend(@Param("startDate") String startDate);

    @Query(value = """
        SELECT CAST(s.created_at AS DATE) as date, 
               CASE WHEN s.is_education = true THEN 'true' ELSE 'false' END as type, 
               COUNT(s.id) as count
        FROM questionnaire_submission s
        WHERE s.submission_status = 'COMPLETED'
          AND (:startDate IS NULL OR s.created_at >= :startDate)
        GROUP BY CAST(s.created_at AS DATE), s.is_education
        ORDER BY date ASC
    """, nativeQuery = true)
    List<Map<String, Object>> getUsageTrend(@Param("startDate") String startDate);

    List<QuestionnaireSubmission> findBySubmissionStatusAndHospital(
            SubmissionStatus status,
            Hospital hospital
    );

}