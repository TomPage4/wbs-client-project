package uk.ac.cf.clientprojectgpten.submission.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.ac.cf.clientprojectgpten.general.dto.HeatmapDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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

// wbs admin trend graph
    @Query(value = """
        SELECT CAST(s.created_at AS DATE) as date, 
               o.complexity as type, 
               COUNT(s.id) as count
        FROM questionnaire_submission s
        JOIN outcome o ON s.final_outcome_id = o.id
        WHERE s.submission_status = 'COMPLETED'
          AND s.is_education = false
          AND (:startDate IS NULL OR s.created_at >= :startDate)
          AND (:hospitalId IS NULL OR s.hospital_id = :hospitalId)
        GROUP BY CAST(s.created_at AS DATE), o.complexity
        ORDER BY date ASC
    """, nativeQuery = true)
    List<Map<String, Object>> getOutcomeTrend(@Param("startDate") String startDate, @Param("hospitalId") Long hospitalId);

    @Query(value = """
        SELECT CAST(s.created_at AS DATE) as date, 
               CASE WHEN s.is_education = true THEN 'true' ELSE 'false' END as type, 
               COUNT(s.id) as count
        FROM questionnaire_submission s
        WHERE s.submission_status = 'COMPLETED'
          AND (:startDate IS NULL OR s.created_at >= :startDate)
          AND (:hospitalId IS NULL OR s.hospital_id = :hospitalId)
        GROUP BY CAST(s.created_at AS DATE), s.is_education
        ORDER BY date ASC
    """, nativeQuery = true)
    List<Map<String, Object>> getUsageTrend(@Param("startDate") String startDate, @Param("hospitalId") Long hospitalId);


    List<QuestionnaireSubmission> findBySubmissionStatusAndHospital(
            SubmissionStatus status,
            Hospital hospital
    );

// wbs admin pie chart
    @Query("SELECT s.category.name, COUNT(s) FROM QuestionnaireSubmission s " +
            "WHERE s.isEducation = false " +
            "AND s.finalOutcome.complexity = :complexity " +
            "AND (:startDate IS NULL OR s.createdAt >= :startDate) " +
            "GROUP BY s.category.name")
    List<Object[]> countCategoryByComplexity(
            @Param("complexity") Complexity complexity,
            @Param("startDate") LocalDateTime startDate);

    @Query("SELECT s.appliedSpecialCase.updatedExplanation, COUNT(s) FROM QuestionnaireSubmission s " +
            "WHERE s.isEducation = false " +
            "AND s.finalOutcome.complexity = 'COMPLEX' " +
            "AND s.appliedSpecialCase IS NOT NULL " +
            "AND (:startDate IS NULL OR s.createdAt >= :startDate) " +
            "GROUP BY s.appliedSpecialCase.updatedExplanation " +
            "ORDER BY COUNT(s) DESC")
    List<Object[]> countTopSpecialCases(
            @Param("startDate") LocalDateTime startDate,
            Pageable pageable);

    // bar chart
    @Query("SELECT s.hospital.name, s.finalOutcome.complexity, COUNT(s) FROM QuestionnaireSubmission s " +
            "WHERE s.isEducation = false " +
            "AND (:startDate IS NULL OR s.createdAt >= :startDate) " +
            "GROUP BY s.hospital.name, s.finalOutcome.complexity")
    List<Object[]> countComplexityByHospital(@Param("startDate") LocalDateTime startDate);

    @Query("""
        SELECT
            question.text,
            COUNT(submissionAnswer.id)
        FROM SubmissionAnswer submissionAnswer
        JOIN submissionAnswer.question question
        JOIN submissionAnswer.questionnaireSubmission questionnaireSubmission
        WHERE questionnaireSubmission.submissionStatus = 'COMPLETED'
          AND questionnaireSubmission.isEducation = false
          AND questionnaireSubmission.finalOutcome IS NOT NULL
          AND (
                (submissionAnswer.answer = true AND question.yesOutcome = questionnaireSubmission.finalOutcome)
             OR (submissionAnswer.answer = false AND question.noOutcome = questionnaireSubmission.finalOutcome)
          )
          AND (:startDate IS NULL OR questionnaireSubmission.completedAt >= :startDate)
        GROUP BY question.text
        ORDER BY COUNT(submissionAnswer.id) DESC
    """)
    List<Object[]> countTopReferralTriggerQuestions(@Param("startDate") LocalDateTime startDate, Pageable pageable);

    @Query("""
        SELECT new uk.ac.cf.clientprojectgpten.general.dto.HeatmapDTO(
            hopsital.latitude,
            hopsital.longitude,
            COUNT(questionnaireSubmission)
        )
        FROM QuestionnaireSubmission questionnaireSubmission
        JOIN questionnaireSubmission.hospital hopsital
        WHERE questionnaireSubmission.submissionStatus = :status
          AND questionnaireSubmission.isEducation = false
          AND hopsital.latitude IS NOT NULL
          AND hopsital.longitude IS NOT NULL
        GROUP BY hopsital.latitude, hopsital.longitude
    """)
        List<HeatmapDTO> findCompletedSubmissionHeatmap(
                @Param("status") SubmissionStatus status
        );
}