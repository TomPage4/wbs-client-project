package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map; // 確保有 import Map

@RestController
@RequestMapping("/wbs/api")
@RequiredArgsConstructor
public class WBSAnalyticsRestController {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @GetMapping("/outcome-trend")
    public List<Map<String, Object>> getOutcomeTrend(@RequestParam(required = false) String period) {
        String startDate = calculateStartDate(period);
        return questionnaireSubmissionRepository.getOutcomeTrend(startDate);
    }

    @GetMapping("/usage-trend")
    public List<Map<String, Object>> getUsageTrend(@RequestParam(required = false) String period) {
        String startDate = calculateStartDate(period);
        return questionnaireSubmissionRepository.getUsageTrend(startDate);
    }

    private String calculateStartDate(String period) {
        if ("overall".equals(period) || period == null || period.isEmpty()) return null;

        LocalDate now = LocalDate.now();
        switch (period) {
            case "1m": return now.minusMonths(1).toString();
            case "3m": return now.minusMonths(3).toString();
            case "6m": return now.minusMonths(6).toString();
            case "1y": return now.minusYears(1).toString();
            default: return null;
        }
    }
}