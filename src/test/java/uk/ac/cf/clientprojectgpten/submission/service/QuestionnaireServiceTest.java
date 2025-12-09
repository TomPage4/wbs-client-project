//package uk.ac.cf.clientprojectgpten.submission.service;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import uk.ac.cf.clientprojectgpten.category.model.Category;
//import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;
//import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
//import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
//import uk.ac.cf.clientprojectgpten.question.model.Question;
//import uk.ac.cf.clientprojectgpten.question.repository.YesNoQuestionRepository;
//import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
//import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
//import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
//import uk.ac.cf.clientprojectgpten.submission.repository.YesNoAnswerRepository;
//import uk.ac.cf.clientprojectgpten.submission.repository.YesNoSubmissionRepository;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.*;
//
//// testing my QuestionnaireService with pure mocks (no Spring context)
//@ExtendWith(MockitoExtension.class)
//class QuestionnaireServiceTest {
//
//    @Mock
//    CategoryRepository categoryRepository;
//
//    @Mock
//    YesNoQuestionRepository questionRepository;
//
//    @Mock
//    YesNoSubmissionRepository submissionRepository;
//
//    @Mock
//    YesNoAnswerRepository answerRepository;
//
//    QuestionnaireService service;
//
//    @BeforeEach
//    void setUp() {
//        service = new QuestionnaireService(
//                categoryRepository,
//                questionRepository,
//                submissionRepository,
//                answerRepository
//        );
//    }
//
//    @Test
//        // testing that startNewSubmission fills core fields and saves to the repo
//    void startNewSubmission_setsFieldsAndSaves() {
//        Category cat = new Category();
//        cat.setId(1L);
//        given(categoryRepository.findById(1L)).willReturn(Optional.of(cat));
//
//        UserAccount user = new UserAccount();
//        user.setId(10L);
//        Hospital hospital = new Hospital();
//        hospital.setId(20L);
//
//        ArgumentCaptor<QuestionnaireSubmission> captor =
//                ArgumentCaptor.forClass(QuestionnaireSubmission.class);
//
//        given(submissionRepository.save(captor.capture()))
//                .willAnswer(invocation -> invocation.getArgument(0));
//
//        QuestionnaireSubmission created =
//                service.startNewSubmission(1L, user, hospital);
//
//        assertThat(created.getCategory()).isEqualTo(cat);
//        assertThat(created.getUser()).isEqualTo(user);
//        assertThat(created.getHospital()).isEqualTo(hospital);
//        assertThat(created.getSubmissionStatus()).isEqualTo(SubmissionStatus.IN_PROGRESS);
//        assertThat(created.getStartedAt()).isNotNull();
//        assertThat(created.getUpdatedAt()).isNotNull();
//
//        verify(submissionRepository).save(any(QuestionnaireSubmission.class));
//    }
//
//    @Test
//        // testing that a yes answer moves to the next question and stores an answer row
//    void recordAnswerAndGetNext_movesToNextQuestionAndStoresAnswer() {
//        QuestionnaireSubmission submission = new QuestionnaireSubmission();
//        submission.setId(1L);
//
//        Question q1 = new Question();
//        q1.setId(100L);
//
//        Question q2 = new Question();
//        q2.setId(200L);
//
//        q1.setYesNextQuestion(q2);
//
//        given(answerRepository.save(any(SubmissionAnswer.class)))
//                .willAnswer(invocation -> invocation.getArgument(0));
//
//        Question next = service.recordAnswerAndGetNext(submission, q1, true);
//
//        assertThat(next).isEqualTo(q2);
//        assertThat(submission.getAnswers()).hasSize(1);
//        SubmissionAnswer stored = submission.getAnswers().get(0);
//        // boolean field -> Lombok getter is isAnswer(), not getAnswer()
//        assertThat(stored.isAnswer()).isTrue();
//        assertThat(stored.getQuestion()).isEqualTo(q1);
//        assertThat(stored.getAnswerOrder()).isEqualTo(1);
//    }
//
//    @Test
//        // testing that a terminal answer sets the final outcome and completes the submission
//    void recordAnswerAndGetNext_setsOutcomeWhenTerminal() {
//        QuestionnaireSubmission submission = new QuestionnaireSubmission();
//        submission.setId(1L);
//
//        Question q1 = new Question();
//        q1.setId(100L);
//
//        Outcome outcome = new Outcome();
//        outcome.setId(999L);
//
//        q1.setNoOutcome(outcome);
//
//        given(answerRepository.save(any(SubmissionAnswer.class)))
//                .willAnswer(invocation -> invocation.getArgument(0));
//        given(submissionRepository.save(submission)).willReturn(submission);
//
//        Question next = service.recordAnswerAndGetNext(submission, q1, false);
//
//        assertThat(next).isNull();
//        assertThat(submission.getFinalOutcome()).isEqualTo(outcome);
//        assertThat(submission.getSubmissionStatus()).isEqualTo(SubmissionStatus.COMPLETED);
//        assertThat(submission.getCompletedAt()).isNotNull();
//    }
//}
