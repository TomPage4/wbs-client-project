package uk.ac.cf.clientprojectgpten.hospital.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.service.WBSViewHospitalService;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSViewHospitalController {

    WBSViewHospitalService wbsViewHospitalService;

    @GetMapping("/hospitals")
    public String wbsShowHospitals(
            Model model,
            @RequestParam(required = false)
            String sort,
            @RequestParam(required = false, defaultValue = "asc")
            String direction
    ) {
        List<Hospital> hospitals = wbsViewHospitalService.findHospitals(
                sort,
                direction
        );

        model.addAttribute("hospitals", hospitals);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);

        return "wbs/view-hospitals";
    }
}
