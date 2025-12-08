package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.ResourceService;

import java.util.List;

@Controller
@AllArgsConstructor
@PreAuthorize("hasAnyRole('HOSPITAL_USER', 'HOSPITAL_ADMIN', 'WBS_ADMIN')")
public class ResourceController {

    ResourceService resourceService;

    @GetMapping("/resources")
    public String showResource(
            Model model,
            @RequestParam(required = false)
            String searchResources
    ) {
        List<Resource> resources = resourceService.searchResources(
                searchResources
        );

        model.addAttribute("resources", resources);
        model.addAttribute("searchResources", searchResources);

        return "user/resources";
    }
}
