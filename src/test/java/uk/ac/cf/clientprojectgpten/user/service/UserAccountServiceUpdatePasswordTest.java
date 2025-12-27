//package uk.ac.cf.clientprojectgpten.user.service;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
//
//import java.util.Optional;
//
//import static org.mockito.Mockito.*;
//
//public class UserAccountServiceUpdatePasswordTest {
//
//    @Test
//    void updateUser_updatesPassword() {
//        // Mock dependencies
//        UserAccountRepository repo = mock(UserAccountRepository.class);
//        PasswordEncoder encoder = mock(PasswordEncoder.class);
//        UserAccountService service = new UserAccountService(repo, encoder);
//
//        // Create a user and initialize required fields
//        UserAccount user = new UserAccount();
//        user.setEmail("abc@test.com");
//        user.setPassword("oldPassword");
//
//        when(repo.findById(1L)).thenReturn(Optional.of(user));
//        when(encoder.encode("newpass")).thenReturn("HASHED");
//
//        UserForm form = new UserForm();
//        form.setEmail("abc@test.com");
//        form.setPassword("newpass");
//        form.setConfirmPassword("newpass");
//
//        service.updateUser(1L, form);
//
//        // Verify that the user was saved
//        verify(repo).save(user);
//    }
//}
