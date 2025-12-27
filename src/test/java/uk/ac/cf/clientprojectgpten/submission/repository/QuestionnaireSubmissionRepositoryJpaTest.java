package uk.ac.cf.clientprojectgpten.submission.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.outcome.model.Complexity;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class QuestionnaireSubmissionRepositoryJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @Test
    void givenTwoHospitals_whenFindBySubmissionStatusAndHospital_thenReturnsOnlyThatHospitalsCompletedSubmissions() {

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

        UserAccount admin1 = new UserAccount();
        admin1.setHospital(hospital1);
        admin1.setFirstName("Liz");
        admin1.setLastName("Hill");
        admin1.setEmail("liz+" + now.toString() + "@example.com");
        admin1.setPassword("password");
        admin1.setUserRole(UserRole.HOSPITAL_ADMIN);
        admin1.setCreatedAt(now);
        admin1.setUpdatedAt(now);
        entityManager.persist(admin1);

        UserAccount admin2 = new UserAccount();
        admin2.setHospital(hospital2);
        admin2.setFirstName("Rob");
        admin2.setLastName("Howard");
        admin2.setEmail("rob+" + now.toString() + "@example.com");
        admin2.setPassword("password");
        admin2.setUserRole(UserRole.HOSPITAL_ADMIN);
        admin2.setCreatedAt(now);
        admin2.setUpdatedAt(now);
        entityManager.persist(admin2);

        Category category = new Category();
        category.setName("ABO");
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        entityManager.persist(category);

        Outcome outcome = new Outcome();
        outcome.setCategory(category);
        outcome.setDefaultExplanation("Default");
        outcome.setComplexity(Complexity.COMPLEX);
        outcome.setCreatedAt(now);
        outcome.setUpdatedAt(now);
        entityManager.persist(outcome);

        QuestionnaireSubmission hospital1Completed = new QuestionnaireSubmission();
        hospital1Completed.setHospital(hospital1);
        hospital1Completed.setUser(admin1);
        hospital1Completed.setCategory(category);
        hospital1Completed.setSubmissionStatus(SubmissionStatus.COMPLETED);
        hospital1Completed.setStartedAt(now.minusHours(2));
        hospital1Completed.setCompletedAt(now.minusHours(1));
        hospital1Completed.setFinalOutcome(outcome);
        hospital1Completed.setEducation(false);
        hospital1Completed.setCreatedAt(now.minusHours(2));
        hospital1Completed.setUpdatedAt(now.minusHours(1));
        entityManager.persist(hospital1Completed);

        QuestionnaireSubmission hospital2Completed = new QuestionnaireSubmission();
        hospital2Completed.setHospital(hospital2);
        hospital2Completed.setUser(admin2);
        hospital2Completed.setCategory(category);
        hospital2Completed.setSubmissionStatus(SubmissionStatus.COMPLETED);
        hospital2Completed.setStartedAt(now.minusHours(4));
        hospital2Completed.setCompletedAt(now.minusHours(3));
        hospital2Completed.setFinalOutcome(outcome);
        hospital2Completed.setEducation(false);
        hospital2Completed.setCreatedAt(now.minusHours(4));
        hospital2Completed.setUpdatedAt(now.minusHours(3));
        entityManager.persist(hospital2Completed);

        QuestionnaireSubmission hospital1InProgress = new QuestionnaireSubmission();
        hospital1InProgress.setHospital(hospital1);
        hospital1InProgress.setUser(admin1);
        hospital1InProgress.setCategory(category);
        hospital1InProgress.setSubmissionStatus(SubmissionStatus.IN_PROGRESS);
        hospital1InProgress.setStartedAt(now.minusMinutes(30));
        hospital1InProgress.setCompletedAt(null);
        hospital1InProgress.setFinalOutcome(null);
        hospital1InProgress.setEducation(false);
        hospital1InProgress.setCreatedAt(now.minusMinutes(30));
        hospital1InProgress.setUpdatedAt(now.minusMinutes(30));
        entityManager.persist(hospital1InProgress);

        entityManager.flush();

//        WHEN
        List<QuestionnaireSubmission> result =
                questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(SubmissionStatus.COMPLETED, hospital1);

//        THEN
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHospital().getId()).isEqualTo(hospital1.getId());
        assertThat(result.get(0).getSubmissionStatus()).isEqualTo(SubmissionStatus.COMPLETED);
    }
}
