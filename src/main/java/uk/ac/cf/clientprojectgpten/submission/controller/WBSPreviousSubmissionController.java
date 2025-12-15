package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.hospital.dto.HospitalAccountDTO;
import uk.ac.cf.clientprojectgpten.submission.dto.WBSPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.WBSPreviousSubmissionService;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSPreviousSubmissionController {

    private final WBSPreviousSubmissionService wbsPreviousSubmissionService;

    @GetMapping("/submissions")
    public String wbsShowPreviousSubmissions(
            Model model,
            @RequestParam(required = false)
            String sort,
            @RequestParam(required = false, defaultValue = "asc")
            String direction,
            @RequestParam(required = false)
            String minDate,
            @RequestParam(required = false)
            String maxDate,
            @RequestParam(required = false)
            List<String> categories,
            @RequestParam(required = false, name = "users")
            List<Long> userIds,
            @RequestParam(required = false, name = "hospitals")
            List<Long> hospitalIds
    ) {

        List<WBSPreviousSubmissionDTO> previousSubmissions = wbsPreviousSubmissionService.findPreviousSubmissions(
                sort,
                direction,
                minDate,
                maxDate,
                categories,
                userIds,
                hospitalIds
        );

        List<String> availableCategories = wbsPreviousSubmissionService.getAvailablePreviousSubmissionCategories();
        List<UserAccountDTO> availableUsers = wbsPreviousSubmissionService.getAvailablePreviousSubmissionUsers();
        List<HospitalAccountDTO> availableHospitals = wbsPreviousSubmissionService.getAvailablePreviousSubmissionHospitals();

        model.addAttribute("previousSubmissions", previousSubmissions);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("minDate", minDate);
        model.addAttribute("maxDate", maxDate);
        model.addAttribute("selectedCategories", categories);
        model.addAttribute("selectedUsers", userIds);
        model.addAttribute("selectedHospitals", hospitalIds);
        model.addAttribute("availableCategories", availableCategories);
        model.addAttribute("availableUsers", availableUsers);
        model.addAttribute("availableHospitals", availableHospitals);

        return "wbs/prev-submissions";
    }
}
