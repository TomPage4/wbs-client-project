package uk.ac.cf.clientprojectgpten.hospital.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.service.HospitalAdminService;
import uk.ac.cf.clientprojectgpten.hospital.web.EditHospitalForm;
import uk.ac.cf.clientprojectgpten.hospital.web.NewHospitalForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.util.List;

@Controller
@RequestMapping("/wbs")
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WbsHospitalAdminController {

    // controller for listing, creating and editing hospitals (WBS admin only)
    private final HospitalAdminService hospitalAdminService;

    public WbsHospitalAdminController(HospitalAdminService hospitalAdminService) {
        this.hospitalAdminService = hospitalAdminService;
    }

    // GET /wbs/hospitals – list all hospitals, with optional search
    @GetMapping("/hospitals")
    public String listHospitals(
            @RequestParam(value = "search", required = false) String search,
            Model model) {

        List<Hospital> hospitals =
                (search != null && !search.isBlank())
                        ? hospitalAdminService.searchHospitals(search)
                        : hospitalAdminService.findAllHospitals();

        model.addAttribute("hospitals", hospitals);
        model.addAttribute("search", search == null ? "" : search);

        return "wbs/hospitals/list";
    }

    // GET /wbs/hospitals/new – show blank create form
    @GetMapping("/hospitals/new")
    public String newHospitalForm(Model model) {
        model.addAttribute("form", new NewHospitalForm());
        return "wbs/hospitals/new";
    }

    // POST /wbs/hospitals/new – validate + create hospital + admin
    @PostMapping("/hospitals/new")
    public String createHospital(@Valid @ModelAttribute("form") NewHospitalForm form,
                                 BindingResult bindingResult,
                                 Model model) {

        // simple password match check
        if (!form.getAdminPassword().equals(form.getAdminPasswordConfirm())) {
            bindingResult.rejectValue("adminPasswordConfirm", "password.mismatch",
                    "Passwords do not match");
        }

        // Admin 2 password match (only if second admin fields used)
        if (StringUtils.hasText(form.getAdmin2Email()) ||
                StringUtils.hasText(form.getAdmin2Password()) ||
                StringUtils.hasText(form.getAdmin2PasswordConfirm())) {

            if (!StringUtils.hasText(form.getAdmin2Password()) ||
                    !form.getAdmin2Password().equals(form.getAdmin2PasswordConfirm())) {
                bindingResult.rejectValue("admin2PasswordConfirm", "password.mismatch",
                        "Passwords do not match");
            }
        }

        if (bindingResult.hasErrors()) {
            return "wbs/hospitals/new";
        }

        hospitalAdminService.createHospitalWithAdmin(form);
        return "redirect:/wbs/hospitals";
    }

    // GET /wbs/hospitals/{id}/edit – load existing hospital + admin into form
    @GetMapping("/hospitals/{hospitalId}/edit")
    public String editHospitalForm(@PathVariable Long hospitalId, Model model) {
        Hospital hospital = hospitalAdminService.getHospital(hospitalId);
        UserAccount admin = hospitalAdminService.getPrimaryAdmin(hospital);

        EditHospitalForm form = new EditHospitalForm();
        form.setName(hospital.getName());
        form.setAddress(String.valueOf(hospital.getAddress()));

        if (admin != null) {
            form.setAdminFirstName(admin.getFirstName());
            form.setAdminLastName(admin.getLastName());
            form.setAdminEmail(admin.getEmail());
        }

        model.addAttribute("hospitalId", hospitalId);
        model.addAttribute("form", form);
        return "wbs/hospitals/edit";
    }

    // POST /wbs/hospitals/{id}/edit – validate + update hospital + admin
    @PostMapping("/hospitals/{hospitalId}/edit")
    public String updateHospital(@PathVariable Long hospitalId,
                                 @Valid @ModelAttribute("form") EditHospitalForm form,
                                 BindingResult bindingResult,
                                 Model model) {

        // Admin 1 password check
        if (StringUtils.hasText(form.getAdminPassword()) ||
                StringUtils.hasText(form.getAdminPasswordConfirm())) {

            if (!form.getAdminPassword().equals(form.getAdminPasswordConfirm())) {
                bindingResult.rejectValue("adminPasswordConfirm", "password.mismatch",
                        "Passwords do not match");
            }
        }

        // Admin 2 password check
        if (StringUtils.hasText(form.getAdmin2Password()) ||
                StringUtils.hasText(form.getAdmin2PasswordConfirm())) {

            if (!form.getAdmin2Password().equals(form.getAdmin2PasswordConfirm())) {
                bindingResult.rejectValue("admin2PasswordConfirm", "password.mismatch",
                        "Passwords do not match");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitalId", hospitalId);
            return "wbs/hospitals/edit";
        }

        hospitalAdminService.updateHospitalAndAdmin(hospitalId, form);
        return "redirect:/wbs/hospitals";
    }
}
