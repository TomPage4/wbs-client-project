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
import java.util.Comparator;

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

        UserAccount admin1 = new UserAccount();
        admin1.setHospital(savedHospital);
        admin1.setFirstName(form.getAdminFirstName());
        admin1.setLastName(form.getAdminLastName());
        admin1.setEmail(form.getAdminEmail());
        admin1.setUserRole(UserRole.HOSPITAL_ADMIN);
        admin1.setCreatedAt(LocalDateTime.now());
        admin1.setUpdatedAt(LocalDateTime.now());
        admin1.setPassword(passwordEncoder.encode(form.getAdminPassword()));

        userAccountRepository.save(admin1);

        // -------- Admin 2 (optional) ----------
        if (form.getAdmin2Email() != null && !form.getAdmin2Email().isBlank()) {
            UserAccount admin2 = new UserAccount();
            admin2.setHospital(savedHospital);
            admin2.setFirstName(form.getAdmin2FirstName());
            admin2.setLastName(form.getAdmin2LastName());
            admin2.setEmail(form.getAdmin2Email());
            admin2.setUserRole(UserRole.HOSPITAL_ADMIN);
            admin2.setCreatedAt(LocalDateTime.now());
            admin2.setUpdatedAt(LocalDateTime.now());

            if (form.getAdmin2Password() != null && !form.getAdmin2Password().isBlank()) {
                admin2.setPassword(passwordEncoder.encode(form.getAdmin2Password()));
            }

            userAccountRepository.save(admin2);
        }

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
    public UserAccount getSecondaryAdmin(Hospital hospital) {
        List<UserAccount> admins =
                userAccountRepository.findByHospitalAndUserRole(hospital, UserRole.HOSPITAL_ADMIN);

        if (admins.isEmpty()) {
            return null;
        }

        // oldest first
        admins.sort(Comparator.comparing(UserAccount::getCreatedAt));

        // second admin if present
        return admins.size() >= 2 ? admins.get(1) : null;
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

        UserAccount admin1 = getPrimaryAdmin(hospital);
        if (admin1 != null) {
            admin1.setFirstName(form.getAdminFirstName());
            admin1.setLastName(form.getAdminLastName());
            admin1.setEmail(form.getAdminEmail());
            admin1.setUpdatedAt(LocalDateTime.now());

            // only change password if a new one was entered
            if (form.getAdminPassword() != null && !form.getAdminPassword().isBlank()) {
                admin1.setPassword(passwordEncoder.encode(form.getAdminPassword()));
            }
        }

        // -------- Admin 2 (optional) ----------
        boolean admin2FormProvided =
                (form.getAdmin2Email() != null && !form.getAdmin2Email().isBlank()) ||
                        (form.getAdmin2FirstName() != null && !form.getAdmin2FirstName().isBlank()) ||
                        (form.getAdmin2LastName() != null && !form.getAdmin2LastName().isBlank());

        if (admin2FormProvided) {
            UserAccount admin2 = getSecondaryAdmin(hospital);

            if (admin2 == null) {
                admin2 = new UserAccount();
                admin2.setHospital(hospital);
                admin2.setUserRole(UserRole.HOSPITAL_ADMIN);
                admin2.setCreatedAt(LocalDateTime.now());
            }

            admin2.setFirstName(form.getAdmin2FirstName());
            admin2.setLastName(form.getAdmin2LastName());
            admin2.setEmail(form.getAdmin2Email());
            admin2.setUpdatedAt(LocalDateTime.now());

            if (form.getAdmin2Password() != null && !form.getAdmin2Password().isBlank()) {
                admin2.setPassword(passwordEncoder.encode(form.getAdmin2Password()));
            }

            userAccountRepository.save(admin2);
        }
    }
}
