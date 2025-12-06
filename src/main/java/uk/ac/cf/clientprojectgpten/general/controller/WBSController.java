package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.general.repository.WBSAnalyticsRepository;

@Controller
@RequestMapping("/wbs")
@RequiredArgsConstructor
public class WBSController {

    private final WBSAnalyticsRepository wbsAnalyticsRepository;

    @GetMapping("")
    public String showWBSDashboard(Model model) {

        model.addAttribute("totalCount", wbsAnalyticsRepository.getTotalCompletedAssessments());
        model.addAttribute("complexCount", wbsAnalyticsRepository.getComplexOutcomesCount());
        model.addAttribute("specialCaseCount", wbsAnalyticsRepository.getSpecialCaseTriggeredCount());


        return "dashboard/wbs_landing";
    }
}