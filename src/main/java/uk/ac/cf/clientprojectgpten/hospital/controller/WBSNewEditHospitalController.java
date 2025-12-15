package uk.ac.cf.clientprojectgpten.hospital.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.hospital.dto.WBSManageHospitalDTO;
import uk.ac.cf.clientprojectgpten.hospital.service.WBSNewEditHospitalService;

@Controller
@RequestMapping("/wbs")
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditHospitalController {

    WBSNewEditHospitalService wbsNewEditHospitalService;

    @GetMapping("/hospitals/new")
    public String newHospital(Model model) {

        model.addAttribute("hospitalForm", new WBSManageHospitalDTO());

        return "wbs/new-hospital";
    }

    @PostMapping("/hospitals")
    public String createHospital(
            @ModelAttribute("hospitalForm") WBSManageHospitalDTO hospitalForm
    ) {

        wbsNewEditHospitalService.createHospital(hospitalForm);

        return "redirect:/wbs/hospitals";
    }

    @GetMapping("/hospitals/{hospitalId}/edit")
    public String editHospital(
            @PathVariable Long hospitalId,
            Model model
    ) {

        WBSManageHospitalDTO hospitalForm = wbsNewEditHospitalService.buildEditForm(hospitalId);

        model.addAttribute("hospitalForm", hospitalForm);
        model.addAttribute("hospitalId", hospitalId);

        return "wbs/edit-hospital";
    }

    @PostMapping("/hospitals/{hospitalId}")
    public String updateHospital(
            @PathVariable Long hospitalId,
            @ModelAttribute("hospitalForm") WBSManageHospitalDTO hospitalForm
    ) {

        wbsNewEditHospitalService.updateHospital(hospitalId, hospitalForm);

        return "redirect:/wbs/hospitals";
    }

    @PostMapping("/hospitals/{hospitalId}/delete")
    public String deleteHospital(
            @PathVariable Long hospitalId
    ) {

        wbsNewEditHospitalService.deleteHospital(hospitalId);

        return "redirect:/wbs/hospitals";
    }

    @PostMapping("/hospitals/{hospitalId}/admins/{adminId}/reset-password")
    public String resetAdminPassword(
            @PathVariable Long hospitalId,
            @PathVariable Long adminId
    ) {
        wbsNewEditHospitalService.resetHospitalAdminPassword(hospitalId, adminId);

        return "redirect:/wbs/hospitals/" + hospitalId + "/edit";
    }
}
