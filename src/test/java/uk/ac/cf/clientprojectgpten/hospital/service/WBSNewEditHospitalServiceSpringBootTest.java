package uk.ac.cf.clientprojectgpten.hospital.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.cf.clientprojectgpten.general.service.AddressToGeoService;
import uk.ac.cf.clientprojectgpten.hospital.dto.WBSManageHospitalDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class WBSNewEditHospitalServiceSpringBootTest {

    @Autowired
    private WBSNewEditHospitalService wbsNewEditHospitalService;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private JavaMailSender mailSender;

    @MockitoBean
    private AddressToGeoService addressToGeoService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void givenValidForm_whenCreateHospital_thenPersistsHospitalAndAdminWithHashedPassword() {

        // GIVEN
        when(addressToGeoService.geocode(anyString())).thenReturn(Optional.of(new double[]{51.5, -3.1}));

        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital");
        form.setHospitalAddress("Heath Park, Cardiff");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Charlie");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("");
        form.setAdminTwoLastName("");
        form.setAdminTwoEmail("");
        form.setAdminTwoConfirmEmail("");

        // WHEN
        wbsNewEditHospitalService.createHospital(form);

        // THEN
        List<Hospital> hospitals = hospitalRepository.findAll();
        assertThat(hospitals).isNotEmpty();

        Hospital created = null;

        for (Hospital hospital : hospitals) {
            if ("Cardiff Hospital".equals(hospital.getName())) {
                created = hospital;
                break;
            }
        }

        assertThat(created).isNotNull();

        List<UserAccount> admins = userAccountRepository.findByHospital(created);
        assertThat(admins).isNotEmpty();

        UserAccount admin = admins.get(0);
        assertThat(admin.getUserRole()).isEqualTo(UserRole.HOSPITAL_ADMIN);
        assertThat(admin.getPassword()).isNotNull();

        assertThat(passwordEncoder.matches("not-the-raw-password", admin.getPassword())).isFalse();

        verify(mailSender, atLeastOnce()).send(any(SimpleMailMessage.class));
    }
}
