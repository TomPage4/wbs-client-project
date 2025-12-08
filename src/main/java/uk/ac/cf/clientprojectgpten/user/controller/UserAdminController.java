package uk.ac.cf.clientprojectgpten.user.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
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

    //Add User//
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

            if (ex.getMessage().contains("email")) {
                model.addAttribute("emailError", ex.getMessage());
            } else if (ex.getMessage().contains("Passwords")) {
                model.addAttribute("passwordError", ex.getMessage());
            }

            model.addAttribute("userForm", form);
            return "admin/newuser";
        }

        return "redirect:/admin/users";
    }

    //Edit User//
    @GetMapping("/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {

        UserAccount user = userAccountService.getUserById(id);

        UserForm form = new UserForm();
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        form.setEmail(user.getEmail());

        model.addAttribute("userId", id);
        model.addAttribute("userForm", form);

        return "admin/edituser";
    }

    @PostMapping("/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute("userForm") UserForm form,
                             Model model) {

        try {
            userAccountService.updateUser(id, form);
        } catch (IllegalArgumentException ex) {

            if (ex.getMessage().contains("email")) {
                model.addAttribute("emailError", ex.getMessage());
            }
            if (ex.getMessage().contains("Passwords")) {
                model.addAttribute("passwordError", ex.getMessage());
            }

            model.addAttribute("userId", id);
            model.addAttribute("userForm", form);

            return "admin/edituser";
        }

        return "redirect:/admin/users";
    }

    //Delete User//
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userAccountService.deleteUser(id);
        return "redirect:/admin/users";
    }
}
