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
    public String createUser(@ModelAttribute("userForm") UserForm form, Model model) {

        try {
            userAccountService.createUserWithHospitalRole(form);
        } catch (IllegalArgumentException ex) {

            // Email error
            if (ex.getMessage().contains("email")) {
                model.addAttribute("emailError", ex.getMessage());
            }

            // Password mismatch error
            else if (ex.getMessage().contains("Passwords")) {
                model.addAttribute("passwordError", ex.getMessage());
            }

            // Refill form
            model.addAttribute("userForm", form);
            return "admin/newuser";
        }

        return "redirect:/admin/users";
    }
}
