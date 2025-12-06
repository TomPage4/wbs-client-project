package uk.ac.cf.clientprojectgpten.general.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class WBSAnalyticsRepository {

    private final JdbcTemplate jdbcTemplate;


    public Integer getTotalCompletedAssessments() {
        String sql = "SELECT COUNT(*) FROM questionnaire_submission WHERE submission_status = 'COMPLETED' AND is_education = false";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public Integer getComplexOutcomesCount() {
        String sql = """
            SELECT COUNT(s.id) 
            FROM questionnaire_submission s
            JOIN outcome o ON s.final_outcome_id = o.id 
            WHERE s.submission_status = 'COMPLETED' 
              AND s.is_education = false
              AND o.complexity = 'COMPLEX'
        """;
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public Integer getSpecialCaseTriggeredCount() {
        // 修正 2: special_case_id -> applied_special_case_id
        String sql = "SELECT COUNT(*) FROM questionnaire_submission WHERE submission_status = 'COMPLETED' AND is_education = false AND applied_special_case_id IS NOT NULL";

        try {
            return jdbcTemplate.queryForObject(sql, Integer.class);
        } catch (Exception e) {
            return 0;
        }
    }


    public List<Map<String, Object>> getComplexityStats() {
        // 修正 3: outcome_id -> final_outcome_id
        String sql = """
            SELECT o.complexity AS label, COUNT(s.id) AS count
            FROM questionnaire_submission s
            JOIN outcome o ON s.final_outcome_id = o.id
            WHERE s.submission_status = 'COMPLETED' 
              AND s.is_education = false
            GROUP BY o.complexity
        """;
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> getHospitalStats() {
        String sql = """
            SELECT h.name AS hospital, COUNT(s.id) AS count
            FROM questionnaire_submission s
            JOIN user_account u ON s.user_id = u.id
            JOIN hospital h ON u.hospital_id = h.id
            WHERE s.submission_status = 'COMPLETED' 
              AND s.is_education = false
            GROUP BY h.name
            ORDER BY count DESC
        """;
        return jdbcTemplate.queryForList(sql);
    }

}