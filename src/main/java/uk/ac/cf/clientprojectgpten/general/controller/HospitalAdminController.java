package uk.ac.cf.clientprojectgpten.general.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class HospitalAdminController {

    @GetMapping("")
    public String showDashboard() {
        return "dashboard/hospital_admin_landing";
    }

    // will add /manage-users and /previous-submissions later
}