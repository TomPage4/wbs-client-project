package uk.ac.cf.clientprojectgpten.user.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.service.EmailService;
import uk.ac.cf.clientprojectgpten.security.service.PasswordGenerator;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@PreAuthorize("hasRole('HOSPITAL_ADMIN')")
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordGenerator passwordGenerator;

    public boolean emailExists(String email) {
        return userAccountRepository.findByEmail(email).isPresent();
    }

    public UserAccount getUserById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    // Logged-in user
    private UserAccount getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new IllegalStateException("No authenticated user found");
        }
        return details.getUser();
    }

    // For manage page list (only same hospital, only hospital users)
    public List<UserAccount> getHospitalUsersForLoggedInAdmin() {

        UserAccount admin = getLoggedInUser();

        if (admin.getHospital() == null) {
            throw new IllegalStateException("Logged-in admin has no hospital");
        }

        return userAccountRepository.findByHospitalAndUserRole(
                admin.getHospital(),
                UserRole.HOSPITAL_USER
        );
    }


    // Add user: random password + email
    public void createHospitalUserAndEmailPassword(UserForm form) {

        if (form == null) {
            throw new IllegalArgumentException("Form must not be null");
        }

        if (form.getFirstName() == null || form.getFirstName().trim().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (form.getLastName() == null || form.getLastName().trim().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (form.getEmail() == null || form.getEmail().trim().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (form.getConfirmEmail() == null || form.getConfirmEmail().trim().isBlank()) {
            throw new IllegalArgumentException("Confirm email is required");
        }

        if (!form.getEmail().equalsIgnoreCase(form.getConfirmEmail())) {
            throw new IllegalArgumentException("Emails do not match");
        }

        if (emailExists(form.getEmail().trim())) {
            throw new IllegalArgumentException("This email is already in use.");
        }

        UserAccount loggedInAdmin = getLoggedInUser();

        if (loggedInAdmin.getHospital() == null) {
            throw new IllegalStateException("Logged-in admin has no hospital");
        }

        String rawPassword = passwordGenerator.generateRandomPassword();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        UserAccount user = new UserAccount();
        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setEmail(form.getEmail().trim());
        user.setPassword(hashedPassword);
        user.setUserRole(UserRole.HOSPITAL_USER);
        user.setHospital(loggedInAdmin.getHospital());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);

        emailService.sendEmail(
                user.getEmail(),
                "Your WBS Hospital User Account",
                emailService.wbsEmailBody(user.getFirstName(), user.getEmail(), rawPassword)
        );
    }

    public UserAccount getHospitalUserForEdit(Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        UserAccount admin = getLoggedInUser();
        UserAccount user = getUserById(userId);

        if (admin.getHospital() == null || user.getHospital() == null ||
                !admin.getHospital().getId().equals(user.getHospital().getId())) {
            throw new IllegalArgumentException("User does not belong to your hospital");
        }

        if (user.getUserRole() != UserRole.HOSPITAL_USER) {
            throw new IllegalArgumentException("You can only manage hospital users");
        }

        return user;
    }

    // Update: no password fields anymore
    public void updateHospitalUser(Long id, UserForm form) {

        UserAccount user = getHospitalUserForEdit(id);

        if (form.getEmail() == null || form.getEmail().trim().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (form.getConfirmEmail() == null || form.getConfirmEmail().trim().isBlank()) {
            throw new IllegalArgumentException("Confirm email is required");
        }

        if (!form.getEmail().equalsIgnoreCase(form.getConfirmEmail())) {
            throw new IllegalArgumentException("Emails do not match");
        }

        String newEmail = form.getEmail().trim();

        if (!user.getEmail().equalsIgnoreCase(newEmail) && emailExists(newEmail)) {
            throw new IllegalArgumentException("This email is already in use.");
        }

        user.setFirstName(form.getFirstName().trim());
        user.setLastName(form.getLastName().trim());
        user.setEmail(newEmail);
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);
    }

    // Reset password: random password + email
    public void resetHospitalUserPasswordAndEmail(Long userId) {

        UserAccount user = getHospitalUserForEdit(userId);

        String rawPassword = passwordGenerator.generateRandomPassword();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        user.setPassword(hashedPassword);
        user.setUpdatedAt(LocalDateTime.now());
        userAccountRepository.save(user);

        emailService.sendEmail(
                user.getEmail(),
                "WBS Password Reset",
                emailService.adminPasswordResetEmailBody(user.getFirstName(), rawPassword)
        );
    }

    // Delete: ensure same hospital + role hospital user
    public void deleteHospitalUser(Long id) {
        UserAccount user = getHospitalUserForEdit(id);
        userAccountRepository.deleteById(user.getId());
    }
}
