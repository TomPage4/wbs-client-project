package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/wbs/api")
@RequiredArgsConstructor
public class WBSAnalyticsRestController {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;
    private final HospitalRepository hospitalRepository;

    @GetMapping("/hospitals")
    public List<Map<String, Object>> getAllHospitals() {
        return hospitalRepository.findAll().stream()
                .map(h -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", h.getId());
                    map.put("name", h.getName());
                    return map;
                })
                .collect(Collectors.toList());
    }


    @GetMapping("/outcome-trend")
    public List<Map<String, Object>> getOutcomeTrend(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Long hospitalId
    ) {
        String startDate = calculateStartDate(period);
        return questionnaireSubmissionRepository.getOutcomeTrend(startDate, hospitalId);
    }

    @GetMapping("/usage-trend")
    public List<Map<String, Object>> getUsageTrend(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) Long hospitalId
    ) {
        String startDate = calculateStartDate(period);
        return questionnaireSubmissionRepository.getUsageTrend(startDate, hospitalId);
    }


    @GetMapping("/category-distribution")
    public Map<String, Long> getCategoryDistribution(
            @RequestParam(defaultValue = "COMPLEX") Complexity complexity,
            @RequestParam(required = false) String period
    ) {
        LocalDateTime startDate = calculateStartDateTime(period);

        List<Object[]> results =
                questionnaireSubmissionRepository.countCategoryByComplexity(complexity, startDate);

        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : results) {
            String categoryName = (String) row[0];
            Long count = (Long) row[1];
            result.put(categoryName, count);
        }
        return result;
    }

    @GetMapping("/top-triggers")
    public Map<String, Long> getTopTriggers(
            @RequestParam(required = false) String period
    ) {
        LocalDateTime startDate = calculateStartDateTime(period);

        List<Object[]> results =
                questionnaireSubmissionRepository.countTopSpecialCases(startDate, PageRequest.of(0, 5));

        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : results) {
            String reason = (String) row[0];
            Long count = (Long) row[1];
            result.merge(reason, count, Long::sum);
        }
        return result;
    }


    private String calculateStartDate(String period) {
        if (period == null || period.isBlank() || "overall".equalsIgnoreCase(period)) {
            return null;
        }

        LocalDate now = LocalDate.now();
        LocalDate start;
        switch (period) {
            case "1m" -> start = now.minusMonths(1);
            case "3m" -> start = now.minusMonths(3);
            case "6m" -> start = now.minusMonths(6);
            case "1y" -> start = now.minusYears(1);
            default -> { return null; }
        }
        return start.toString();
    }


    private LocalDateTime calculateStartDateTime(String period) {
        if (period == null || period.isBlank() || "overall".equalsIgnoreCase(period)) {
            return null;
        }

        LocalDate now = LocalDate.now();
        return switch (period) {
            case "1m" -> now.minusMonths(1).atStartOfDay();
            case "3m" -> now.minusMonths(3).atStartOfDay();
            case "6m" -> now.minusMonths(6).atStartOfDay();
            case "1y" -> now.minusYears(1).atStartOfDay();
            default -> null;
        };
    }


    @GetMapping("/hospital-insights")
    public List<Map<String, Object>> getHospitalInsights(@RequestParam(required = false) String period) {

        LocalDateTime startDate = calculateStartDateTime(period);
        List<Object[]> results = questionnaireSubmissionRepository.countComplexityByHospital(startDate);
        return results.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("hospital", row[0]);
            map.put("complexity", row[1].toString());
            map.put("count", row[2]);
            return map;
        }).collect(Collectors.toList());
    }

    @GetMapping("/referral-triggers")
    public Map<String, Long> getReferralTriggers(
            @RequestParam(required = false) String period
    ) {
        LocalDateTime startDate = calculateStartDateTime(period);

        List<Object[]> results =
                questionnaireSubmissionRepository.countTopReferralTriggerQuestions(
                        startDate,
                        PageRequest.of(0, 5)
                );

        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : results) {
            String questionText = (String) row[0];
            Long count = (Long) row[1];
            result.put(questionText, count);
        }

        return result;
    }
}
