package uk.ac.cf.clientprojectgpten.specialcase.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDTO;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSFindSpecialCaseService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSFindSpecialCaseController {

    private final WBSFindSpecialCaseService wbsFindSpecialCaseService;

    @GetMapping("/special-cases")
    public String showSpecialCases(
            Model model,
            @RequestParam(required = false)
            String sort,
            @RequestParam(required = false, defaultValue = "asc")
            String direction,
            @RequestParam(required = false)
            List<String> categories,
            @RequestParam(required = false, name = "specialCaseActive")
            List<String> specialCaseActiveFilter
            ) {

        List<WBSSpecialCaseDTO> specialCases = wbsFindSpecialCaseService.findOutcomesWithMultiplePaths(
                sort,
                direction,
                categories,
                specialCaseActiveFilter
        );

        List<String> availableCategories = wbsFindSpecialCaseService.getAvailableSpecialCaseCategories(specialCases);

        model.addAttribute("specialCases", specialCases);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("selectedCategories", categories);
        model.addAttribute("availableCategories", availableCategories);
        model.addAttribute("specialCaseActive", specialCaseActiveFilter);

        return "wbs/special-cases";
    }
}
