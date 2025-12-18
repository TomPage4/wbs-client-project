package uk.ac.cf.clientprojectgpten.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);

    List<UserAccount> findByHospital(Hospital hospital);

    Optional<UserAccount> findFirstByHospitalAndUserRoleOrderByCreatedAtAsc(Hospital hospital, UserRole role);

    List<UserAccount> findByHospitalAndUserRole(Hospital hospital, UserRole userRole);
}