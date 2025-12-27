//package uk.ac.cf.clientprojectgpten.user.service;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
//
//import static org.mockito.Mockito.*;
//
//public class UserAccountServiceDeleteTest {
//
//    @Test
//    void deleteUser_callsRepository() {
//        UserAccountRepository repo = mock(UserAccountRepository.class);
//        PasswordEncoder encoder = mock(PasswordEncoder.class);
//        UserAccountService service = new UserAccountService(repo, encoder);
//
//        service.deleteUser(5L);
//
//        verify(repo, times(1)).deleteById(5L);
//    }
//}
