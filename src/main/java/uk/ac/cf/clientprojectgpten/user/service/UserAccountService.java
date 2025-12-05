package uk.ac.cf.clientprojectgpten.user.service;

import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;

    // TESTING VERSION — No PasswordEncoder
    public UserAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public boolean emailExists(String email) {
        return userAccountRepository.findByEmail(email).isPresent();
    }

    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    public void createUserWithHospitalRole(UserForm form) {

        // Validation: email already exists
        if (emailExists(form.getEmail())) {
            throw new IllegalArgumentException("This email is already in use.");
        }

        // Validation: passwords must match
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        UserAccount user = new UserAccount();
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEmail(form.getEmail());

        // TESTING ONLY — store RAW password
        user.setPassword(form.getPassword());

        user.setUserRole(UserRole.HOSPITAL_USER);

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);
    }
}
