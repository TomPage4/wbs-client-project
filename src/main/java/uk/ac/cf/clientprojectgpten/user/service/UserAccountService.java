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

    public UserAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    // Get all users
    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    // Create user without encoding password (for testing only!)
    public void createUserWithHospitalRole(UserForm form) {
        UserAccount user = new UserAccount();
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEmail(form.getEmail());

        // FOR TESTING ONLY - raw password (do not use in production)
        user.setPassword(form.getPassword());

        user.setUserRole(UserRole.HOSPITAL_USER);

        // Set timestamps
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userAccountRepository.save(user);
    }
}
