package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.submission.dto.AdminPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.AdminPreviousSubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.PreviousSubmissionService;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;

import java.util.List;

@Controller
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminPreviousSubmissionController {

    private final AdminPreviousSubmissionService adminPreviousSubmissionService;
    private final PreviousSubmissionService previousSubmissionService;

    @GetMapping("/submissions")
    public String adminShowPreviousSubmissions(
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
            List<Long> userIds
    ) {

        List<AdminPreviousSubmissionDTO> previousSubmissions = adminPreviousSubmissionService.findPreviousSubmissions(
                sort,
                direction,
                minDate,
                maxDate,
                categories,
                userIds
        );

        List<String> availableCategories = adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories();
        List<UserAccountDTO> availableUsers = adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(previousSubmissionService.getCurrentUserHospital());

        model.addAttribute("previousSubmissions", previousSubmissions);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("minDate", minDate);
        model.addAttribute("maxDate", maxDate);
        model.addAttribute("selectedCategories", categories);
        model.addAttribute("selectedUsers", userIds);
        model.addAttribute("availableCategories", availableCategories);
        model.addAttribute("availableUsers", availableUsers);

        return "admin/prev-submissions";
    }
}

