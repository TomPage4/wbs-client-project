package uk.ac.cf.clientprojectgpten.user.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserAccountRepository userAccountRepository,
                              PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userAccountRepository.findByEmail(email).isPresent();
    }

    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    public UserAccount getUserById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    //Logged in user//
    private UserAccount getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new IllegalStateException("No authenticated user found");
        }
        return details.getUser();
    }

    //Add User//
    public void createUserWithHospitalRole(UserForm form) {

        if (emailExists(form.getEmail())) {
            throw new IllegalArgumentException("This email is already in use.");
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // Logged-in admin determines hospital assignment
        UserAccount loggedInAdmin = getLoggedInUser();

        UserAccount user = new UserAccount();
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setUserRole(UserRole.HOSPITAL_USER);

        // Assign same hospital as admin
        user.setHospital(loggedInAdmin.getHospital());

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);
    }

    //Update//
    public void updateUser(Long id, UserForm form) {

        UserAccount user = getUserById(id);

        if (!user.getEmail().equals(form.getEmail()) && emailExists(form.getEmail())) {
            throw new IllegalArgumentException("This email is already in use.");
        }

        if (form.getPassword() != null && !form.getPassword().isBlank()) {

            if (!form.getPassword().equals(form.getConfirmPassword())) {
                throw new IllegalArgumentException("Passwords do not match.");
            }

            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEmail(form.getEmail());
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);
    }

    //Delete//
    public void deleteUser(Long id) {
        userAccountRepository.deleteById(id);
    }
}
