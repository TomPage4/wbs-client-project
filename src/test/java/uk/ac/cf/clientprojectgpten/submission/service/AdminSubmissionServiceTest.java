package uk.ac.cf.clientprojectgpten.submission.service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionAnswer;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.repository.SubmissionAnswerRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.repository.UserAccountRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminSubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @Mock
    private SubmissionAnswerRepository submissionAnswerRepository;

    @Mock
    private RecommendationService recommendationService;

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private AdminSubmissionService adminSubmissionService;

    @Test
    void findBySubmissionId_returnsRecommendationWhenSubmissionHasFinalOutcome() {

//        GIVEN
        Long submissionId = 10L;
        Long outcomeId = 5L;
        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(submissionId);
        submission.setFinalOutcome(outcome);

        RecommendationResultDTO recommendationResultDTO = new RecommendationResultDTO(
                submissionId,
                outcomeId,
                true,
                "Test explanation",
                null
        );

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(recommendationService.createRecommendation(outcomeId, submissionId)).thenReturn(recommendationResultDTO);
        RecommendationResultDTO result = adminSubmissionService.findBySubmissionId(submissionId);

//        THEN
        assertNotNull(result);
        assertEquals(submissionId, result.getSubmissionId());
        assertEquals(outcomeId, result.getOutcomeId());
        assertEquals("Test explanation", result.getExplanation());
        verify(questionnaireSubmissionRepository).findById(submissionId);
        verify(recommendationService).createRecommendation(outcomeId, submissionId);
    }

    @Test
    void findBySubmissionId_throwsIllegalArgumentExceptionWhenSubmissionNotFound() {

//        GIVEN
        Long submissionId = 99L;

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminSubmissionService.findBySubmissionId(submissionId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Submission not found"));
        verify(questionnaireSubmissionRepository).findById(submissionId);
        verifyNoInteractions(recommendationService);
    }

    @Test
    void findBySubmissionId_throwsIllegalStateExceptionWhenSubmissionHasNoFinalOutcome() {

//        GIVEN
        Long submissionId = 20L;
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(submissionId);
        submission.setFinalOutcome(null);

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> adminSubmissionService.findBySubmissionId(submissionId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Submission not completed yet"));
        verify(questionnaireSubmissionRepository).findById(submissionId);
        verifyNoInteractions(recommendationService);
    }

    @Test
    void findUserBySubmissionId_returnsUserFromSubmission() {

//        GIVEN
        Long submissionId = 40L;
        UserAccount user = new UserAccount();
        user.setId(200L);
        user.setFirstName("Test");
        user.setLastName("User");
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(submissionId);
        submission.setUser(user);

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        UserAccount result = adminSubmissionService.findUserBySubmissionId(submissionId);

//        THEN
        assertNotNull(result);
        assertSame(user, result);
        verify(questionnaireSubmissionRepository).findById(submissionId);
    }

    @Test
    void findUserBySubmissionId_throwsRuntimeExceptionWhenSubmissionNotFound() {

//        GIVEN
        Long submissionId = 41L;

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> adminSubmissionService.findUserBySubmissionId(submissionId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Could not find submission"));
        verify(questionnaireSubmissionRepository).findById(submissionId);
    }
}
