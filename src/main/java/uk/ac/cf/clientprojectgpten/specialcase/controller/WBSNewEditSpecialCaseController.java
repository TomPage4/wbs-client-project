package uk.ac.cf.clientprojectgpten.specialcase.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSNewEditSpecialCaseService;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSSpecialCaseDetailsService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditSpecialCaseController {

    private final WBSNewEditSpecialCaseService wbsNewEditSpecialCaseService;
    private final WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @GetMapping("/special-cases/{outcomeId}/new")
    public String newSpecialCase(@PathVariable Long outcomeId, @RequestParam("routeIndex") int routeIndex, Model model) {

        WBSSpecialCaseDetailDTO detail = wbsNewEditSpecialCaseService.getSpecialCaseDetail(outcomeId, routeIndex);
        WBSQuestionRouteViewDTO selectedRoute = detail.getRoutes().get(routeIndex);

        SpecialCase specialCase = new SpecialCase();
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);
        specialCase.setOutcome(outcome);

        model.addAttribute("specialCase", specialCase);
        model.addAttribute("categoryName", detail.getCategoryName());
        model.addAttribute("outcomeId", outcomeId);
        model.addAttribute("routeQuestions", selectedRoute.getQuestions());
        model.addAttribute("routeExpectedAnswers", selectedRoute.getExpectedAnswers());
        model.addAttribute("routeIndex", routeIndex);

        return "wbs/new-special-case";
    }

    @PostMapping("/special-cases")
    public String createSpecialCase(@ModelAttribute("specialCase") SpecialCase specialCase, @RequestParam("routeIndex") int routeIndex) {

        SpecialCase saved = wbsNewEditSpecialCaseService.saveSpecialCase(specialCase, routeIndex);
        Long outcomeId = saved.getOutcome().getId();
        return "redirect:/wbs/special-cases/" + outcomeId;
    }

    @GetMapping("/special-cases/{id}/edit")
    public String editSpecialCase(@PathVariable Long id, Model model) {

        SpecialCase specialCase = wbsNewEditSpecialCaseService.findByIdValidated(id);
        Long outcomeId = specialCase.getOutcome().getId();

        WBSSpecialCaseDetailDTO detail = wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId);

        WBSQuestionRouteViewDTO selectedRoute = null;

        for (WBSQuestionRouteViewDTO route : detail.getRoutes()) {
            if (id.equals(route.getSpecialCaseId())) {
                selectedRoute = route;
                break;
            }
        }

        if (selectedRoute == null) {
            throw new IllegalStateException("No route found for special case id " + id);
        }

        model.addAttribute("specialCase", specialCase);
        model.addAttribute("categoryName", detail.getCategoryName());
        model.addAttribute("outcomeId", outcomeId);
        model.addAttribute("routeQuestions", selectedRoute.getQuestions());

        return "wbs/edit-special-case";
    }

    @PostMapping("/special-cases/{id}/edit")
    public String updateSpecialCase(@PathVariable Long id,
                                    @ModelAttribute("specialCase") SpecialCase formSpecialCase) {

        SpecialCase updated = wbsNewEditSpecialCaseService.updateSpecialCase(id, formSpecialCase);
        Long outcomeId = updated.getOutcome().getId();

        return "redirect:/wbs/special-cases/" + outcomeId;
    }

    @PostMapping("/special-cases/{id}/delete")
    public String deleteSpecialCase(@PathVariable Long id) {

        Long outcomeId = wbsNewEditSpecialCaseService.deleteAndReturnOutcomeId(id);
        return "redirect:/wbs/special-cases/" + outcomeId;
    }
}
