package uk.ac.cf.clientprojectgpten.hospital.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Sort;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class HospitalRepositoryDataJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Test
    void givenHospitalsWithDifferentNames_whenFindAllSortedByNameAsc_thenReturnsInNameOrder() {

//        GIVEN
        LocalDateTime now = LocalDateTime.now();

        Hospital hospital1 = new Hospital();
        hospital1.setName("Hospital One");
        hospital1.setAddress("Address One");
        hospital1.setCreatedAt(now);
        hospital1.setUpdatedAt(now);
        entityManager.persist(hospital1);

        Hospital hospital2 = new Hospital();
        hospital2.setName("Hospital Two");
        hospital2.setAddress("Address Two");
        hospital2.setCreatedAt(now);
        hospital2.setUpdatedAt(now);
        entityManager.persist(hospital2);

        entityManager.flush();

//        WHEN
        List<Hospital> result = hospitalRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));

//        THEN
        assertThat(result).extracting(Hospital::getName).containsSubsequence("Hospital One", "Hospital Two");
    }
}