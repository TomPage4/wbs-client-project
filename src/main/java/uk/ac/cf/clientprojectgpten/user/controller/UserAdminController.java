package uk.ac.cf.clientprojectgpten.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.service.UserAccountService;

@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    private final UserAccountService userAccountService;

    public UserAdminController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    // Manage Users list
    @GetMapping
    public String manageUsers(Model model) {
        model.addAttribute("users", userAccountService.getAllUsers());
        return "admin/manageusers";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "admin/newuser";
    }

    @PostMapping("/new")
    public String createUser(@ModelAttribute("userForm") UserForm form) {

        userAccountService.createUserWithHospitalRole(form);

        return "redirect:/admin/users";
    }
}
