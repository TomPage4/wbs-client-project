package uk.ac.cf.clientprojectgpten.hospital.service;

import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.general.service.AddressToGeoService;
import uk.ac.cf.clientprojectgpten.hospital.dto.WBSManageHospitalDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;
import uk.ac.cf.clientprojectgpten.general.service.EmailService;
import uk.ac.cf.clientprojectgpten.security.service.PasswordGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@AllArgsConstructor
@PreAuthorize("hasRole('WBS_ADMIN')")
public class WBSNewEditHospitalService {

    HospitalRepository hospitalRepository;
    UserAccountRepository userAccountRepository;
    EmailService emailService;
    PasswordGenerator passwordGenerator;
    PasswordEncoder passwordEncoder;
    AddressToGeoService addressToGeoService;

    public void createHospital(WBSManageHospitalDTO form) {

        validateHospitalForm(form);

        Hospital newHospital = new Hospital();
        newHospital.setName(form.getHospitalName());
        newHospital.setAddress(form.getHospitalAddress());
        newHospital.setCreatedAt(LocalDateTime.now());
        newHospital.setUpdatedAt(LocalDateTime.now());

        Optional<double[]> coords = addressToGeoService.geocode(form.getHospitalAddress());

        if (coords.isEmpty()) {
//            throw new IllegalArgumentException(
//                    "Unable to determine location for the provided hospital address"
//            );
        } else {
            newHospital.setLatitude(coords.get()[0]);
            newHospital.setLongitude(coords.get()[1]);
        }


        Hospital savedHospital = hospitalRepository.save(newHospital);

        UserAccount newAdminOne = new UserAccount();
        newAdminOne.setFirstName(form.getAdminOneFirstName());
        newAdminOne.setLastName(form.getAdminOneLastName());
        newAdminOne.setEmail(form.getAdminOneEmail());
        newAdminOne.setHospital(savedHospital);
        newAdminOne.setUserRole(UserRole.HOSPITAL_ADMIN);
        newAdminOne.setCreatedAt(LocalDateTime.now());
        newAdminOne.setUpdatedAt(LocalDateTime.now());

        String adminOneRawPassword = passwordGenerator.generateRandomPassword();
        String adminOneEncryptedPassword = passwordEncoder.encode(adminOneRawPassword);
        newAdminOne.setPassword(adminOneEncryptedPassword);
        emailService.sendEmail(
                form.getAdminOneEmail(),
                "Your WBS Hospital Admin Account",
                emailService.wbsEmailBody(form.getAdminOneFirstName(), form.getAdminOneEmail(), adminOneRawPassword)
        );

        userAccountRepository.save(newAdminOne);

        if (!form.getAdminTwoFirstName().isEmpty() && !form.getAdminTwoLastName().isEmpty() && !form.getAdminTwoEmail().isEmpty()) {
            UserAccount newAdminTwo = new UserAccount();
            newAdminTwo.setFirstName(form.getAdminTwoFirstName());
            newAdminTwo.setLastName(form.getAdminTwoLastName());
            newAdminTwo.setEmail(form.getAdminTwoEmail());
            newAdminTwo.setHospital(savedHospital);
            newAdminTwo.setUserRole(UserRole.HOSPITAL_ADMIN);
            newAdminTwo.setCreatedAt(LocalDateTime.now());
            newAdminTwo.setUpdatedAt(LocalDateTime.now());

            String adminTwoRawPassword = passwordGenerator.generateRandomPassword();
            String adminTwoEncryptedPassword = passwordEncoder.encode(adminTwoRawPassword);
            newAdminTwo.setPassword(adminTwoEncryptedPassword);
            emailService.sendEmail(
                    form.getAdminTwoEmail(),
                    "Your WBS Hospital Admin Account",
                    emailService.wbsEmailBody(form.getAdminTwoFirstName(), form.getAdminTwoEmail(), adminTwoRawPassword)
            );

            userAccountRepository.save(newAdminTwo);
        }
    }

    public WBSManageHospitalDTO buildEditForm(Long hospitalId) {

        if (hospitalId == null || hospitalId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        List<UserAccount> admins = userAccountRepository.findByHospital(hospital);

        WBSManageHospitalDTO returnedForm = new WBSManageHospitalDTO();

        returnedForm.setAdminOneId(admins.get(0).getId());
        returnedForm.setHospitalName(hospital.getName());
        returnedForm.setHospitalAddress(hospital.getAddress());
        returnedForm.setAdminOneFirstName(admins.get(0).getFirstName());
        returnedForm.setAdminOneLastName(admins.get(0).getLastName());
        returnedForm.setAdminOneEmail(admins.get(0).getEmail());
        returnedForm.setAdminOneConfirmEmail(admins.get(0).getEmail());
        if (admins.size() > 1 && admins.get(1) != null) {
            returnedForm.setAdminTwoId(admins.get(1).getId());
            returnedForm.setAdminTwoFirstName(admins.get(1).getFirstName());
            returnedForm.setAdminTwoLastName(admins.get(1).getLastName());
            returnedForm.setAdminTwoEmail(admins.get(1).getEmail());
            returnedForm.setAdminTwoConfirmEmail(admins.get(1).getEmail());
        }

        return returnedForm;
    }

    public void updateHospital(Long hospitalId, WBSManageHospitalDTO form) {

        if (hospitalId == null || hospitalId <= 0) {
            throw new IllegalArgumentException("Invalid hospital ID");
        }

        validateHospitalForm(form);

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        List<UserAccount> admins = userAccountRepository.findByHospital(hospital);

        boolean addressChanged =
                !hospital.getAddress().equalsIgnoreCase(form.getHospitalAddress());

        hospital.setName(form.getHospitalName());
        hospital.setAddress(form.getHospitalAddress());
        hospital.setUpdatedAt(LocalDateTime.now());

        if (addressChanged) {
            Optional<double[]> coords =
                    addressToGeoService.geocode(form.getHospitalAddress());

            if (coords.isEmpty()) {
                throw new IllegalArgumentException(
                        "Unable to determine location for the updated hospital address"
                );
            }

            hospital.setLatitude(coords.get()[0]);
            hospital.setLongitude(coords.get()[1]);
        }

        UserAccount adminOne = admins.get(0);
        adminOne.setFirstName(form.getAdminOneFirstName());
        adminOne.setLastName(form.getAdminOneLastName());
        adminOne.setEmail(form.getAdminOneEmail());
        adminOne.setUpdatedAt(LocalDateTime.now());

        boolean adminTwoProvided =
                !form.getAdminTwoFirstName().isEmpty()
                        && !form.getAdminTwoLastName().isEmpty()
                        && !form.getAdminTwoEmail().isEmpty();

        if (adminTwoProvided) {

            if (admins.size() > 1) {
                UserAccount adminTwo = admins.get(1);
                adminTwo.setFirstName(form.getAdminTwoFirstName());
                adminTwo.setLastName(form.getAdminTwoLastName());
                adminTwo.setEmail(form.getAdminTwoEmail());
                adminTwo.setUpdatedAt(LocalDateTime.now());

            } else {
                UserAccount newAdminTwo = new UserAccount();
                newAdminTwo.setFirstName(form.getAdminTwoFirstName());
                newAdminTwo.setLastName(form.getAdminTwoLastName());
                newAdminTwo.setEmail(form.getAdminTwoEmail());
                newAdminTwo.setHospital(hospital);
                newAdminTwo.setUserRole(UserRole.HOSPITAL_ADMIN);
                newAdminTwo.setCreatedAt(LocalDateTime.now());
                newAdminTwo.setUpdatedAt(LocalDateTime.now());

                String rawPassword = passwordGenerator.generateRandomPassword();
                newAdminTwo.setPassword(passwordEncoder.encode(rawPassword));

                emailService.sendEmail(
                        newAdminTwo.getEmail(),
                        "Your WBS Hospital Admin Account",
                        emailService.wbsEmailBody(
                                newAdminTwo.getFirstName(),
                                newAdminTwo.getEmail(),
                                rawPassword
                        )
                );

                admins.add(newAdminTwo);
            }
        }

        hospitalRepository.save(hospital);
        userAccountRepository.saveAll(admins);
    }

    public void deleteHospital(Long hospitalId) {

        if (hospitalId == null || hospitalId <= 0) {
            throw new IllegalArgumentException("Invalid hospital ID");
        }

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        List<UserAccount> admins = userAccountRepository.findByHospital(hospital);

        userAccountRepository.deleteAll(admins);

        hospitalRepository.delete(hospital);
    }

    public void resetHospitalAdminPassword(Long hospitalId, Long adminId) {

        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found"));

        UserAccount admin = userAccountRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        if (admin.getHospital() == null || !admin.getHospital().getId().equals(hospital.getId())) {
            throw new IllegalArgumentException("Admin does not belong to this hospital");
        }

        if (admin.getUserRole() != UserRole.HOSPITAL_ADMIN) {
            throw new IllegalArgumentException("User is not a hospital admin");
        }

        String rawPassword = passwordGenerator.generateRandomPassword();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        admin.setPassword(hashedPassword);
        admin.setUpdatedAt(LocalDateTime.now());
        userAccountRepository.save(admin);

        emailService.sendEmail(
                admin.getEmail(),
                "WBS Password Reset",
                emailService.wbsPasswordResetEmailBody(admin.getFirstName(), rawPassword)
        );
    }

    public void validateHospitalForm(WBSManageHospitalDTO form) {

        if (form == null) {
            throw new IllegalArgumentException("Hospital form must not be null");
        }
        if (form.getHospitalName() == null || form.getHospitalName().trim().isBlank()) {
            throw new IllegalArgumentException("Hospital name is required");
        }
        if (form.getHospitalName().length() > 150) {
            throw new IllegalArgumentException("Hospital name too long");
        }
        if (form.getHospitalAddress() == null || form.getHospitalAddress().trim().isBlank()) {
            throw new IllegalArgumentException("Hospital address is required");
        }
        if (form.getHospitalAddress().length() > 255) {
            throw new IllegalArgumentException("Hospital address too long");
        }
        if (form.getAdminOneFirstName() == null || form.getAdminOneFirstName().trim().isBlank()) {
            throw new IllegalArgumentException("Admin one first name is required");
        }
        if (form.getAdminOneFirstName().length() > 50) {
            throw new IllegalArgumentException("Admin one first name too long");
        }
        if (form.getAdminOneLastName() == null || form.getAdminOneLastName().trim().isBlank()) {
            throw new IllegalArgumentException("Admin one last name is required");
        }
        if (form.getAdminOneLastName().length() > 50) {
            throw new IllegalArgumentException("Admin one last name too long");
        }
        if (form.getAdminOneEmail() == null || form.getAdminOneEmail().trim().isBlank()) {
            throw new IllegalArgumentException("Admin one email is required");
        }
        if (form.getAdminOneEmail().length() > 255) {
            throw new IllegalArgumentException("Admin one email too long");
        }
        if (!form.getAdminOneEmail().equalsIgnoreCase(form.getAdminOneConfirmEmail())) {
            throw new IllegalArgumentException("Admin one confirm email does not match");
        }

        boolean firstNameEmpty = form.getAdminTwoFirstName() == null || form.getAdminTwoFirstName().trim().isBlank();
        boolean lastNameEmpty = form.getAdminTwoLastName() == null || form.getAdminTwoLastName().trim().isBlank();
        boolean emailEmpty = form.getAdminTwoEmail() == null || form.getAdminTwoEmail().trim().isBlank();

        if (!firstNameEmpty || !lastNameEmpty || !emailEmpty) {
            if (firstNameEmpty || lastNameEmpty || emailEmpty) {
                throw new IllegalArgumentException("Second admin must have all fields filled or all empty");
            }
            if (form.getAdminTwoFirstName().length() > 50) {
                throw new IllegalArgumentException("Admin two first name too long");
            }
            if (form.getAdminTwoLastName().length() > 50) {
                throw new IllegalArgumentException("Admin two last name too long");
            }
            if (form.getAdminTwoEmail().length() > 255) {
                throw new IllegalArgumentException("Admin two email too long");
            }
            if (!form.getAdminTwoEmail().equalsIgnoreCase(form.getAdminTwoConfirmEmail())) {
                throw new IllegalArgumentException("Admin two confirm email does not match");
            }
        }
    }
}
