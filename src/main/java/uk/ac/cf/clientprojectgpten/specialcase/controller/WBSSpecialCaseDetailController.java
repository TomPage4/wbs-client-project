package uk.ac.cf.clientprojectgpten.specialcase.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSSpecialCaseDetailsService;


@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSSpecialCaseDetailController {

    private final WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @GetMapping("/special-cases/{outcomeId}")
    public String showSpecialCaseDetail(@PathVariable Long outcomeId, Model model) {
        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId);
        model.addAttribute("detail", detail);
        return "wbs/special-case-details";
    }
}
