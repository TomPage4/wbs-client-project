package uk.ac.cf.clientprojectgpten.specialcase.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSNewSpecialCaseService;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSSpecialCaseDetailsService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSNewSpecialCaseController {

    private final WBSNewSpecialCaseService wbsNewSpecialCaseService;
    private final WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @GetMapping("/special-cases/{outcomeId}/new")
    public String newSpecialCase(@PathVariable Long outcomeId, @RequestParam("routeIndex") int routeIndex, Model model) {

        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId);

        if (routeIndex < 0 || routeIndex >= detail.getPaths().size()) {
            throw new IllegalArgumentException("Invalid route index " + routeIndex);
        }

        WBSQuestionRouteViewDTO selectedRoute = detail.getPaths().get(routeIndex);

        SpecialCase specialCase = new SpecialCase();
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);
        specialCase.setOutcome(outcome);

        model.addAttribute("specialCase", specialCase);
        model.addAttribute("categoryName", detail.getCategoryName());
        model.addAttribute("outcomeId", outcomeId);
        model.addAttribute("routeQuestions", selectedRoute.getQuestions());
        model.addAttribute("routeIndex", routeIndex);

        return "wbs/new-special-case";
    }

    @PostMapping("/special-cases")
    public String createSpecialCase(@ModelAttribute("specialCase") SpecialCase specialCase, @RequestParam("routeIndex") int routeIndex) {

        SpecialCase saved = wbsNewSpecialCaseService.saveSpecialCase(specialCase, routeIndex);
        Long outcomeId = saved.getOutcome().getId();
        return "redirect:/wbs/special-cases/" + outcomeId;
    }
}
