package uk.ac.cf.clientprojectgpten.user.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.service.UserAccountService;

@Controller
@RequestMapping("/admin/users")
@AllArgsConstructor
@PreAuthorize("hasRole('HOSPITAL_ADMIN')")
public class UserAdminController {

    private final UserAccountService userAccountService;

    @GetMapping
    public String manageUsers(Model model) {
        model.addAttribute("users", userAccountService.getHospitalUsersForLoggedInAdmin());
        return "admin/manageusers";
    }

    // Add User
    @GetMapping("/new")
    public String newUserForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "admin/newuser";
    }

    @PostMapping("/new")
    public String createUser(@ModelAttribute("userForm") UserForm form, Model model) {
        try {
            userAccountService.createHospitalUserAndEmailPassword(form);
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("email")) {
                model.addAttribute("emailError", ex.getMessage());
            }
            model.addAttribute("userForm", form);
            return "admin/newuser";
        }
        return "redirect:/admin/users";
    }

    // Edit User
    @GetMapping("/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {

        UserAccount user = userAccountService.getHospitalUserForEdit(id);

        UserForm form = new UserForm();
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        form.setEmail(user.getEmail());
        form.setConfirmEmail(user.getEmail());

        model.addAttribute("userId", id);
        model.addAttribute("userForm", form);

        return "admin/edituser";
    }

    @PostMapping("/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute("userForm") UserForm form,
                             Model model) {

        try {
            userAccountService.updateHospitalUser(id, form);
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("email")) {
                model.addAttribute("emailError", ex.getMessage());
            }

            model.addAttribute("userId", id);
            model.addAttribute("userForm", form);
            return "admin/edituser";
        }

        return "redirect:/admin/users";
    }

    // Reset Password (NEW)
    @PostMapping("/{id}/reset-password")
    public String resetUserPassword(@PathVariable Long id) {
        userAccountService.resetHospitalUserPasswordAndEmail(id);
        return "redirect:/admin/users/" + id + "/edit";
    }

    // Delete User
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userAccountService.deleteHospitalUser(id);
        return "redirect:/admin/users";
    }
}
