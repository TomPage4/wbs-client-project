package uk.ac.cf.clientprojectgpten.submission.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.model.UserRole;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SubmissionAnswerRepositoryJpaTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SubmissionAnswerRepository submissionAnswerRepository;

    @Test
    void givenAnswersOutOfOrder_whenFindByQuestionnaireSubmissionIdOrderByAnswerOrderAsc_thenReturnsInCorrectOrder() {

//        GIVEN
        LocalDateTime now = LocalDateTime.now();

        Hospital hospital = new Hospital();
        hospital.setName("Hospital A");
        hospital.setAddress("Address A");
        hospital.setCreatedAt(now);
        hospital.setUpdatedAt(now);
        entityManager.persist(hospital);

        UserAccount user = new UserAccount();
        user.setHospital(hospital);
        user.setFirstName("Alice");
        user.setLastName("Jones");
        user.setEmail("alice.answers+" + now.toString() + "@example.com");
        user.setPassword("hashed");
        user.setUserRole(UserRole.HOSPITAL_ADMIN);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        entityManager.persist(user);

        Category category = new Category();
        category.setName("ABO");
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        entityManager.persist(category);

        Question question1 = new Question();
        question1.setCategory(category);
        question1.setText("Question 1?");
        question1.setStart(true);
        question1.setCreatedAt(now);
        question1.setUpdatedAt(now);
        entityManager.persist(question1);

        Question question2 = new Question();
        question2.setCategory(category);
        question2.setText("Question 2?");
        question2.setStart(false);
        question2.setCreatedAt(now);
        question2.setUpdatedAt(now);
        entityManager.persist(question2);

        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setHospital(hospital);
        submission.setUser(user);
        submission.setCategory(category);
        submission.setSubmissionStatus(SubmissionStatus.COMPLETED);
        submission.setStartedAt(now.minusHours(1));
        submission.setCompletedAt(now.minusMinutes(10));
        submission.setEducation(false);
        submission.setCreatedAt(now.minusHours(1));
        submission.setUpdatedAt(now.minusMinutes(10));
        entityManager.persist(submission);

        SubmissionAnswer second = new SubmissionAnswer();
        second.setQuestionnaireSubmission(submission);
        second.setQuestion(question2);
        second.setAnswer(false);
        second.setAnswerOrder(2);
        second.setAnswerTime(now.minusMinutes(20));
        entityManager.persist(second);

        SubmissionAnswer first = new SubmissionAnswer();
        first.setQuestionnaireSubmission(submission);
        first.setQuestion(question1);
        first.setAnswer(true);
        first.setAnswerOrder(1);
        first.setAnswerTime(now.minusMinutes(30));
        entityManager.persist(first);

        entityManager.flush();

//        WHEN
        List<SubmissionAnswer> answers =
                submissionAnswerRepository.findByQuestionnaireSubmissionIdOrderByAnswerOrderAsc(submission.getId());

//        THEN
        assertThat(answers).hasSize(2);
        assertThat(answers.get(0).getAnswerOrder()).isEqualTo(1);
        assertThat(answers.get(1).getAnswerOrder()).isEqualTo(2);
        assertThat(answers.get(0).getQuestion().getText()).isEqualTo("Question 1?");
        assertThat(answers.get(1).getQuestion().getText()).isEqualTo("Question 2?");
    }
}