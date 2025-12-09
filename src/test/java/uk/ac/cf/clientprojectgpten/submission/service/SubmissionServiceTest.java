package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @Mock
    private RecommendationService recommendationService;

    @InjectMocks
    private SubmissionService submissionService;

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

//       WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(recommendationService.createRecommendation(outcomeId, submissionId)).thenReturn(recommendationResultDTO);

        RecommendationResultDTO result = submissionService.findBySubmissionId(submissionId);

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

//        GIVEN / WHEN
        Long submissionId = 99L;
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> submissionService.findBySubmissionId(submissionId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Submission not found"));
        verify(questionnaireSubmissionRepository).findById(submissionId);
        verifyNoInteractions(recommendationService);
    }

    @Test
    void findBySubmissionId_throwsIllegalStateExceptionWhenSubmissionHasNoFinalOutcome() {

//        Given
        Long submissionId = 20L;
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(submissionId);
        submission.setFinalOutcome(null);

//        WHEN
        when(questionnaireSubmissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> submissionService.findBySubmissionId(submissionId)
        );

//        THEN
        assertTrue(exception.getMessage().contains("Submission not completed yet"));
        verify(questionnaireSubmissionRepository).findById(submissionId);
        verifyNoInteractions(recommendationService);
    }
}
