package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.WBSNewEditResourceService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditResourceController {

    private final WBSNewEditResourceService wbsNewEditResourceService;

    @GetMapping("/resources/{resourceId}/edit")
    public String editResource(
            @PathVariable("resourceId") Long resourceId,
            Model model
    ) {
        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }

        Resource form = wbsNewEditResourceService.buildEditForm(resourceId);

        model.addAttribute("resourceForm", form);

        return "wbs/edit-resource";
    }

    @PostMapping("/resources/{resourceId}")
    public String updateResource(
            @PathVariable Long resourceId,
            @ModelAttribute("resourceForm") Resource resourceForm
    ) {
        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }

        wbsNewEditResourceService.updateResource(resourceId, resourceForm);
        return "redirect:/wbs/resources";
    }

    @PostMapping("/resources/{resourceId}/delete")
    public String deleteResource(
            @PathVariable Long resourceId
    ) {
        if (resourceId == null || resourceId <= 0) {
            throw new IllegalArgumentException("Invalid resource ID");
        }

        wbsNewEditResourceService.deleteResource(resourceId);
        return "redirect:/wbs/resources";
    }

    @GetMapping("/resources/new")
    public String newResource(
            Model model
    ) {
        model.addAttribute("resourceForm", new Resource());

        return "wbs/new-resource";
    }

    @PostMapping("/resources")
    public String createResource(
            @ModelAttribute("resourceForm") Resource resourceForm
    ) {

        wbsNewEditResourceService.createResource(resourceForm);
        return "redirect:/wbs/resources";
    }
}
