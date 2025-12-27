//package uk.ac.cf.clientprojectgpten.user.service;
//
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
//import uk.ac.cf.clientprojectgpten.user.dto.UserForm;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
//import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//public class UserAccountServiceCreateTest {
//
//    @Test
//    void createUser_assignsHospitalAndSaves() {
//        UserAccountRepository repo = mock(UserAccountRepository.class);
//        PasswordEncoder encoder = mock(PasswordEncoder.class);
//        UserAccountService service = new UserAccountService(repo, encoder);
//
//        Hospital hospital = new Hospital();
//        hospital.setId(1L);
//
//        UserAccount admin = new UserAccount();
//        admin.setId(10L);
//        admin.setHospital(hospital);
//
//        CustomUserDetails cud = new CustomUserDetails(admin);
//        Authentication auth = mock(Authentication.class);
//        when(auth.getPrincipal()).thenReturn(cud);
//
//        SecurityContext sc = mock(SecurityContext.class);
//        when(sc.getAuthentication()).thenReturn(auth);
//        SecurityContextHolder.setContext(sc);
//
//        when(encoder.encode("pass123")).thenReturn("HASH");
//
//        UserForm form = new UserForm();
//        form.setFirstName("A");
//        form.setLastName("B");
//        form.setEmail("x@test.com");
//        form.setPassword("pass123");
//        form.setConfirmPassword("pass123");
//
//        service.createUserWithHospitalRole(form);
//
//        verify(repo, times(1)).save(any(UserAccount.class));
//    }
//}
