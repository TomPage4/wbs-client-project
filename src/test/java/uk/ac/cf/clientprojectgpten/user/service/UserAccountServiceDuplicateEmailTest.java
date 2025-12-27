//package uk.ac.cf.clientprojectgpten.user.service;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
//import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.*;
//
//public class UserAccountServiceDuplicateEmailTest {
//
//    @Test
//    void createUser_duplicateEmail_throwsException() {
//        UserAccountRepository repo = mock(UserAccountRepository.class);
//        PasswordEncoder encoder = mock(PasswordEncoder.class);
//        UserAccountService service = new UserAccountService(repo, encoder);
//
//        when(repo.findByEmail("x@test.com")).thenReturn(Optional.of(new uk.ac.cf.clientprojectgpten.user.model.UserAccount()));
//
//        UserForm form = new UserForm();
//        form.setEmail("x@test.com");
//        form.setPassword("a");
//        form.setConfirmPassword("a");
//
//        assertThrows(IllegalArgumentException.class, () -> service.createUserWithHospitalRole(form));
//    }
//}
