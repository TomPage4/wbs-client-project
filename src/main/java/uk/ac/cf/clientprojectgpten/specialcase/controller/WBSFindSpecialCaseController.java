package uk.ac.cf.clientprojectgpten.specialcase.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDTO;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSFindSpecialCaseService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSFindSpecialCaseController {

    private final WBSFindSpecialCaseService wbsFindSpecialCaseService;

    @GetMapping("/special-cases")
    public String showSpecialCases(Model model) {
        List<WBSSpecialCaseDTO> specialCases = wbsFindSpecialCaseService.findOutcomesWithMultiplePaths();
        model.addAttribute("specialCases", specialCases);
        return "wbs/special-cases";
    }
}
