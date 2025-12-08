// src/main/java/uk/ac/cf/clientprojectgpten/hospital/service/HospitalAdminService.java
package uk.ac.cf.clientprojectgpten.hospital.service;

import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.repository.HospitalRepository;
import uk.ac.cf.clientprojectgpten.hospital.web.EditHospitalForm;
import uk.ac.cf.clientprojectgpten.hospital.web.NewHospitalForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HospitalAdminService {

    // service layer for creating, listing and editing hospitals + their main admin
    private final HospitalRepository hospitalRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public HospitalAdminService(HospitalRepository hospitalRepository,
                                UserAccountRepository userAccountRepository,
                                PasswordEncoder passwordEncoder) {
        this.hospitalRepository = hospitalRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // create a new hospital and its first HOSPITAL_ADMIN user from the form
    @Transactional
    public Hospital createHospitalWithAdmin(NewHospitalForm form) {
        Hospital hospital = new Hospital();
        hospital.setName(form.getName());
        hospital.setAddress(form.getAddress());
        hospital.setCreatedAt(LocalDateTime.now());
        hospital.setUpdatedAt(LocalDateTime.now());

        Hospital savedHospital = hospitalRepository.save(hospital);

        UserAccount admin = new UserAccount();
        admin.setHospital(savedHospital);
        admin.setFirstName(form.getAdminFirstName());
        admin.setLastName(form.getAdminLastName());
        admin.setEmail(form.getAdminEmail());
        admin.setUserRole(UserRole.HOSPITAL_ADMIN);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());
        admin.setPassword(passwordEncoder.encode(form.getAdminPassword()));

        userAccountRepository.save(admin);

        return savedHospital;
    }

    // get all hospitals for the WBS admin list page
    public List<Hospital> findAllHospitals() {
        return hospitalRepository.findAll();
    }

    // load a single hospital or fail fast if not found
    public Hospital getHospital(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found: " + id));
    }

    // find the first HOSPITAL_ADMIN user for this hospital (primary admin)
    public UserAccount getPrimaryAdmin(Hospital hospital) {
        return userAccountRepository
                .findFirstByHospitalAndUserRoleOrderByCreatedAtAsc(hospital, UserRole.HOSPITAL_ADMIN)
                .orElse(null);
    }

    // simple in-memory search on name, address, or HS-{id}
    public List<Hospital> searchHospitals(String searchTerm) {
        String term = searchTerm.toLowerCase();

        return findAllHospitals().stream()
                .filter(h ->
                        (h.getName() != null && h.getName().toLowerCase().contains(term)) ||
                                (h.getAddress() != null && h.getAddress().toLowerCase().contains(term)) ||
                                ("HS-" + h.getId()).toLowerCase().contains(term)
                )
                .toList();
    }

    // update hospital details + its primary admin using the edit form
    @Transactional
    public void updateHospitalAndAdmin(Long hospitalId, EditHospitalForm form) {
        Hospital hospital = getHospital(hospitalId);

        hospital.setName(form.getName());
        hospital.setAddress(form.getAddress());
        hospital.setUpdatedAt(LocalDateTime.now());

        UserAccount admin = getPrimaryAdmin(hospital);
        if (admin != null) {
            admin.setFirstName(form.getAdminFirstName());
            admin.setLastName(form.getAdminLastName());
            admin.setEmail(form.getAdminEmail());
            admin.setUpdatedAt(LocalDateTime.now());

            // only change password if a new one was entered
            if (form.getAdminPassword() != null && !form.getAdminPassword().isBlank()) {
                admin.setPassword(passwordEncoder.encode(form.getAdminPassword()));
            }
        }
    }
}
