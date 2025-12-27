package uk.ac.cf.clientprojectgpten.hospital.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import uk.ac.cf.clientprojectgpten.general.service.AddressToGeoService;
import uk.ac.cf.clientprojectgpten.general.service.EmailService;
import uk.ac.cf.clientprojectgpten.hospital.dto.WBSManageHospitalDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.security.service.PasswordGenerator;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WBSNewEditHospitalServiceTest {

    @Mock
    HospitalRepository hospitalRepository;

    @Mock
    UserAccountRepository userAccountRepository;

    @Mock
    EmailService emailService;

    @Mock
    PasswordGenerator passwordGenerator;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    AddressToGeoService addressToGeoService;

    @InjectMocks
    WBSNewEditHospitalService service;

    @Test
    void givenValidFormWithoutAdminTwo_whenCreateHospital_thenSavesHospitalCreatesOneAdminHashesPasswordAndSendsEmail() {

//        GIVEN
        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital");
        form.setHospitalAddress("Heath Park, Cardiff");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Admin");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("");
        form.setAdminTwoLastName("");
        form.setAdminTwoEmail("");
        form.setAdminTwoConfirmEmail("");

        when(addressToGeoService.geocode(form.getHospitalAddress()))
                .thenReturn(Optional.of(new double[]{51.5, -3.1}));

        Hospital savedHospital = new Hospital();
        savedHospital.setId(10L);

//        WHEN
        when(hospitalRepository.save(any(Hospital.class))).thenReturn(savedHospital);

        when(passwordGenerator.generateRandomPassword()).thenReturn("RawPassword123!");
        when(passwordEncoder.encode("RawPassword123!")).thenReturn("HashedPassword");

        when(emailService.wbsEmailBody("Charlie", "charlie@ch.com", "RawPassword123!"))
                .thenReturn("Welcome body");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createHospital(form);

//        THEN
        ArgumentCaptor<Hospital> hospitalCaptor = ArgumentCaptor.forClass(Hospital.class);
        verify(hospitalRepository).save(hospitalCaptor.capture());

        Hospital hospitalArg = hospitalCaptor.getValue();
        assertEquals("Cardiff Hospital", hospitalArg.getName());
        assertEquals("Heath Park, Cardiff", hospitalArg.getAddress());
        assertNotNull(hospitalArg.getCreatedAt());
        assertNotNull(hospitalArg.getUpdatedAt());
        assertEquals(51.5, hospitalArg.getLatitude());
        assertEquals(-3.1, hospitalArg.getLongitude());

        ArgumentCaptor<UserAccount> userCaptor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(userCaptor.capture());

        UserAccount savedAdmin = userCaptor.getValue();
        assertEquals("Charlie", savedAdmin.getFirstName());
        assertEquals("Admin", savedAdmin.getLastName());
        assertEquals("charlie@ch.com", savedAdmin.getEmail());
        assertSame(savedHospital, savedAdmin.getHospital());
        assertEquals(UserRole.HOSPITAL_ADMIN, savedAdmin.getUserRole());
        assertEquals("HashedPassword", savedAdmin.getPassword());
        assertNotNull(savedAdmin.getCreatedAt());
        assertNotNull(savedAdmin.getUpdatedAt());

        verify(emailService).wbsEmailBody("Charlie", "charlie@ch.com", "RawPassword123!");
        verify(emailService).sendEmail(
                eq("charlie@ch.com"),
                eq("Your WBS Hospital Admin Account"),
                eq("Welcome body")
        );

        verify(userAccountRepository, never()).saveAll(anyList());
    }

    @Test
    void givenValidFormWithAdminTwo_whenCreateHospital_thenCreatesTwoAdminsAndSendsTwoEmails() {

//        GIVEN
        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital");
        form.setHospitalAddress("Heath Park, Cardiff");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Admin");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("Percy");
        form.setAdminTwoLastName("Admin");
        form.setAdminTwoEmail("percy@ch.com");
        form.setAdminTwoConfirmEmail("percy@ch.com");

        when(addressToGeoService.geocode(form.getHospitalAddress())).thenReturn(Optional.empty());

        Hospital savedHospital = new Hospital();
        savedHospital.setId(10L);

//        WHEN
        when(hospitalRepository.save(any(Hospital.class))).thenReturn(savedHospital);

        when(passwordGenerator.generateRandomPassword()).thenReturn("RawPassword123!");
        when(passwordEncoder.encode("RawPassword123!")).thenReturn("HashedPassword");

        when(emailService.wbsEmailBody("Charlie", "charlie@ch.com", "RawPassword123!"))
                .thenReturn("Body for Charlie");
        when(emailService.wbsEmailBody("Percy", "percy@ch.com", "RawPassword123!"))
                .thenReturn("Body for Percy");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createHospital(form);

//        THEN
        verify(userAccountRepository, times(2)).save(any(UserAccount.class));

        verify(emailService).wbsEmailBody("Charlie", "charlie@ch.com", "RawPassword123!");
        verify(emailService).wbsEmailBody("Percy", "percy@ch.com", "RawPassword123!");

        verify(emailService, times(1)).sendEmail(
                eq("charlie@ch.com"),
                eq("Your WBS Hospital Admin Account"),
                eq("Body for Charlie")
        );
        verify(emailService, times(1)).sendEmail(
                eq("percy@ch.com"),
                eq("Your WBS Hospital Admin Account"),
                eq("Body for Percy")
        );
    }

    @Test
    void givenNullForm_whenCreateHospital_thenThrowsIllegalArgumentException() {

//        GIVEN / WHEN / THEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.createHospital(null)
        );
        assertTrue(exception.getMessage().contains("Hospital form must not be null"));
    }

    @Test
    void givenInvalidHospitalId_whenBuildEditForm_thenThrowsIllegalArgumentException() {

//        GIVEN
        Long invalidHospitalId = 0L;

//        WHEN / THEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.buildEditForm(invalidHospitalId)
        );
        assertTrue(exception.getMessage().contains("Invalid category ID"));
    }

    @Test
    void givenAdminNotInHospital_whenResetHospitalAdminPassword_thenThrowsIllegalArgumentException() {

//        GIVEN
        Hospital hospital = new Hospital();
        hospital.setId(1L);

        Hospital otherHospital = new Hospital();
        otherHospital.setId(2L);

        UserAccount admin = new UserAccount();
        admin.setId(5L);
        admin.setHospital(otherHospital);
        admin.setUserRole(UserRole.HOSPITAL_ADMIN);

//        WHEN
        when(hospitalRepository.findById(1L)).thenReturn(Optional.of(hospital));
        when(userAccountRepository.findById(5L)).thenReturn(Optional.of(admin));

//        THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.resetHospitalAdminPassword(1L, 5L)
        );
        assertTrue(ex.getMessage().contains("Admin does not belong to this hospital"));
    }

    @Test
    void givenNonHospitalAdminUser_whenResetHospitalAdminPassword_thenThrowsIllegalArgumentException() {

//        GIVEN
        Hospital hospital = new Hospital();
        hospital.setId(1L);

        UserAccount admin = new UserAccount();
        admin.setId(5L);
        admin.setHospital(hospital);
        admin.setUserRole(UserRole.HOSPITAL_USER);

//        WHEN
        when(hospitalRepository.findById(1L)).thenReturn(Optional.of(hospital));
        when(userAccountRepository.findById(5L)).thenReturn(Optional.of(admin));

//        THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.resetHospitalAdminPassword(1L, 5L)
        );
        assertTrue(ex.getMessage().contains("User is not a hospital admin"));
    }

    @Test
    void givenValidHospitalAndAdmin_whenResetHospitalAdminPassword_thenHashesPasswordPersistsAndSendsEmail() {

//        GIVEN
        Hospital hospital = new Hospital();
        hospital.setId(1L);

        UserAccount admin = new UserAccount();
        admin.setId(5L);
        admin.setFirstName("Charlie");
        admin.setEmail("charlie@ch.com");
        admin.setHospital(hospital);
        admin.setUserRole(UserRole.HOSPITAL_ADMIN);

//        WHEN
        when(hospitalRepository.findById(1L)).thenReturn(Optional.of(hospital));
        when(userAccountRepository.findById(5L)).thenReturn(Optional.of(admin));

        when(passwordGenerator.generateRandomPassword()).thenReturn("RawPassword123!");
        when(passwordEncoder.encode("RawPassword123!")).thenReturn("HashedPassword");

        when(emailService.wbsPasswordResetEmailBody("Charlie", "RawPassword123!"))
                .thenReturn("Reset body");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.resetHospitalAdminPassword(1L, 5L);

//        THEN
        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());

        UserAccount saved = captor.getValue();
        assertEquals("HashedPassword", saved.getPassword());
        assertNotNull(saved.getUpdatedAt());

        verify(emailService).wbsPasswordResetEmailBody("Charlie", "RawPassword123!");
        verify(emailService).sendEmail(
                eq("charlie@ch.com"),
                eq("WBS Password Reset"),
                eq("Reset body")
        );
    }

    @Test
    void givenChangedAddress_whenUpdateHospital_andGeocodeEmpty_thenThrowsIllegalArgumentException() {

//        GIVEN
        Long hospitalId = 1L;

        Hospital hospital = new Hospital();
        hospital.setId(hospitalId);
        hospital.setName("Old");
        hospital.setAddress("Old Address");
        hospital.setUpdatedAt(LocalDateTime.now().minusDays(1));

        UserAccount adminOne = new UserAccount();
        adminOne.setId(11L);
        adminOne.setFirstName("Charlie");
        adminOne.setLastName("Admin");
        adminOne.setEmail("charlie@ch.com");

//        WHEN
        when(hospitalRepository.findById(hospitalId)).thenReturn(Optional.of(hospital));
        when(userAccountRepository.findByHospital(hospital)).thenReturn(List.of(adminOne));

        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("New");
        form.setHospitalAddress("New Address");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Admin");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("");
        form.setAdminTwoLastName("");
        form.setAdminTwoEmail("");
        form.setAdminTwoConfirmEmail("");

        when(addressToGeoService.geocode("New Address")).thenReturn(Optional.empty());

//        THEN
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.updateHospital(hospitalId, form)
        );
        assertTrue(ex.getMessage().contains("Unable to determine location for the updated hospital address"));
    }
}
