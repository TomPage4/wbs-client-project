package uk.ac.cf.clientprojectgpten.user.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserAccountRepositoryDataJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Test
    void givenTwoHospitalsWithUsers_whenFindByHospital_thenReturnsOnlyUsersForThatHospital() {

//        GIVEN
        LocalDateTime now = LocalDateTime.now();

        Hospital hospital1 = new Hospital();
        hospital1.setName("Hospital One");
        hospital1.setAddress("Address 1");
        hospital1.setCreatedAt(now);
        hospital1.setUpdatedAt(now);
        entityManager.persist(hospital1);

        Hospital hospital2 = new Hospital();
        hospital2.setName("Hospital Two");
        hospital2.setAddress("Address 2");
        hospital2.setCreatedAt(now);
        hospital2.setUpdatedAt(now);
        entityManager.persist(hospital2);

        UserAccount user1 = new UserAccount();
        user1.setHospital(hospital1);
        user1.setFirstName("Charlie");
        user1.setLastName("Smith");
        user1.setEmail("charlie@h1.com");
        user1.setPassword("hashed");
        user1.setUserRole(UserRole.HOSPITAL_ADMIN);
        user1.setCreatedAt(now);
        user1.setUpdatedAt(now);
        entityManager.persist(user1);

        UserAccount user2 = new UserAccount();
        user2.setHospital(hospital2);
        user2.setFirstName("Elliot");
        user2.setLastName("Max");
        user2.setEmail("elliot@h2.wales");
        user2.setPassword("hashed");
        user2.setUserRole(UserRole.HOSPITAL_ADMIN);
        user2.setCreatedAt(now);
        user2.setUpdatedAt(now);
        entityManager.persist(user2);

        entityManager.flush();

//        WHEN
        List<UserAccount> result = userAccountRepository.findByHospital(hospital1);

//        THEN
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("charlie@h1.com");
        assertThat(result.get(0).getHospital().getId()).isEqualTo(hospital1.getId());
    }
}
