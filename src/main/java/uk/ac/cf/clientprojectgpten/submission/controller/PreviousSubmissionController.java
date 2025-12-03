package uk.ac.cf.clientprojectgpten.submission.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.submission.dto.PreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.PreviousSubmissionService;

import java.util.List;

@Controller
@AllArgsConstructor
public class PreviousSubmissionController {

    private final PreviousSubmissionService previousSubmissionService;

    @GetMapping("/submissions")
    public String showPreviousSubmissions(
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
            List<String> categories
    ) {

        List<PreviousSubmissionDTO> previousSubmissions = previousSubmissionService.findPreviousSubmissions(
                sort,
                direction,
                minDate,
                maxDate,
                categories
        );

        List<String> availableCategories = previousSubmissionService.getAvailablePreviousSubmissionCategories(previousSubmissions);

        model.addAttribute("previousSubmissions", previousSubmissions);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("minDate", minDate);
        model.addAttribute("maxDate", maxDate);
        model.addAttribute("selectedCategories", categories);
        model.addAttribute("availableCategories", availableCategories);

        return "user/prev-submissions";
    }
}
