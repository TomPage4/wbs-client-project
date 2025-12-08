package uk.ac.cf.clientprojectgpten.general.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.WBSViewResourceService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSViewResourceController {

    WBSViewResourceService wbsViewResourceService;

    @GetMapping("/resources")
    public String wbsShowResource(
            Model model,
            @RequestParam(required = false)
            String searchResources
    ) {
        List<Resource> resources = wbsViewResourceService.wbsSearchResources(
                searchResources
        );

        model.addAttribute("resources", resources);
        model.addAttribute("searchResources", searchResources);

        return "wbs/view-resources";
    }
}