package uk.ac.cf.clientprojectgpten.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);
}
