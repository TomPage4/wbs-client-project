package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import uk.ac.cf.clientprojectgpten.general.dto.HeatmapDTO;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@RequiredArgsConstructor
public class WBSController {

    private final QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @GetMapping("")
    public String showWBSDashboard(Model model) {

        long totalCount = questionnaireSubmissionRepository
                .countBySubmissionStatusAndIsEducationFalse(SubmissionStatus.COMPLETED);

        long complexCount = questionnaireSubmissionRepository
                .countBySubmissionStatusAndIsEducationFalseAndFinalOutcome_Complexity(SubmissionStatus.COMPLETED, Complexity.COMPLEX);

        long specialCaseCount = questionnaireSubmissionRepository
                .countBySubmissionStatusAndIsEducationFalseAndAppliedSpecialCaseIsNotNull(SubmissionStatus.COMPLETED);

        model.addAttribute("totalCount", totalCount);
        model.addAttribute("complexCount", complexCount);
        model.addAttribute("specialCaseCount", specialCaseCount);

        return "dashboard/wbs_landing";
    }

    @GetMapping("/heatmap-data")
    @ResponseBody
    public List<HeatmapDTO> getHeatmapData() {
        return questionnaireSubmissionRepository
                .findCompletedSubmissionHeatmap(SubmissionStatus.COMPLETED);
    }
}