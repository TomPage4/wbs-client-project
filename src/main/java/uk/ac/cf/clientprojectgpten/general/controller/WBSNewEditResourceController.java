package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.WBSNewEditResourceService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
public class WBSNewEditResourceController {

    private final WBSNewEditResourceService wbsNewEditResourceService;

    @GetMapping("/resources/{resourceId}/edit")
    public String editResource(
            @PathVariable("resourceId") Long resourceId,
            Model model
    ) {

        Resource form = wbsNewEditResourceService.buildEditForm(resourceId);

        model.addAttribute("resourceForm", form);

        return "wbs/edit-resource";
    }

    @PostMapping("/resources/{resourceId}")
    public String updateResource(
            @PathVariable Long resourceId,
            @ModelAttribute("resourceForm") Resource resourceForm
    ) {
        wbsNewEditResourceService.updateResource(resourceId, resourceForm);
        return "redirect:/wbs/resources";
    }

    @PostMapping("/resources/{resourceId}/delete")
    public String deleteResource(
            @PathVariable Long resourceId
    ) {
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
