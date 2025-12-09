package uk.ac.cf.clientprojectgpten.hospital.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.hospital.web.NewHospitalForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalAdminServiceTest {

    @Mock
    HospitalRepository hospitalRepository;

    @Mock
    UserAccountRepository userAccountRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    HospitalAdminService hospitalAdminService;

    @Test
        // testing that creating a hospital + admin encodes password and saves both entities
    void createHospitalWithAdmin_encodesPasswordAndSavesEntities() {
        NewHospitalForm form = new NewHospitalForm();
        form.setName("New Hospital");
        form.setAddress("123 Street");
        form.setAdminFirstName("Alex");
        form.setAdminLastName("Smith");
        form.setAdminEmail("alex@example.com");
        form.setAdminPassword("plainPassword");
        form.setAdminPasswordConfirm("plainPassword");

        when(passwordEncoder.encode("plainPassword")).thenReturn("hashedPassword");

        hospitalAdminService.createHospitalWithAdmin(form);

        // hospital saved
        verify(hospitalRepository).save(any(Hospital.class));

        // capture saved user
        ArgumentCaptor<UserAccount> userCaptor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(userCaptor.capture());

        UserAccount savedUser = userCaptor.getValue();
        assertThat(savedUser.getPassword()).isEqualTo("hashedPassword");
        assertThat(savedUser.getUserRole()).isEqualTo(UserRole.HOSPITAL_ADMIN);
        assertThat(savedUser.getEmail()).isEqualTo("alex@example.com");

        // encoder used once
        verify(passwordEncoder).encode("plainPassword");
    }
}
