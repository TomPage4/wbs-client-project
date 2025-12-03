package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.submission.dto.PreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreviousSubmissionServiceTest {

    @Mock
    QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @InjectMocks
    PreviousSubmissionService previousSubmissionService;

    @Test
    void findPreviousSubmissions_sortsByCategoryAscending_andFiltersCompletedOnly() {
        // GIVEN
        QuestionnaireSubmission s1 = buildSubmission(1L, "ABO Grouping",
                LocalDateTime.of(2025, 1, 10, 12, 0));
        QuestionnaireSubmission s2 = buildSubmission(2L, "RhD",
                LocalDateTime.of(2025, 1, 5, 9, 0));
        QuestionnaireSubmission s3 = buildSubmission(3L, "Antibody ID",
                LocalDateTime.of(2025, 1, 1, 8, 0));

        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(Arrays.asList(s1, s2, s3));

        // WHEN
        List<PreviousSubmissionDTO> result = previousSubmissionService.findPreviousSubmissions(
                "category",
                "asc",
                null,
                null,
                null
        );

        // THEN
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getCategory()).isEqualTo("ABO Grouping");
        assertThat(result.get(1).getCategory()).isEqualTo("Antibody ID");
        assertThat(result.get(2).getCategory()).isEqualTo("RhD");
    }

    @Test
    void findPreviousSubmissions_filtersByDateRange_andCategory() {
        // GIVEN
        QuestionnaireSubmission submission1 = buildSubmission(1L, "ABO Grouping",
                LocalDateTime.of(2025, 1, 1, 10, 0));
        QuestionnaireSubmission submission2 = buildSubmission(2L, "ABO Grouping",
                LocalDateTime.of(2025, 1, 15, 10, 0));
        QuestionnaireSubmission submission3 = buildSubmission(3L, "RhD",
                LocalDateTime.of(2025, 1, 20, 10, 0));

        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(Arrays.asList(submission1, submission2, submission3));

        // WHEN
        List<PreviousSubmissionDTO> result = previousSubmissionService.findPreviousSubmissions(
                "completionDate",
                "asc",
                "2025-01-10",
                "2025-01-31",
                Collections.singletonList("ABO Grouping")
        );

        // THEN
        assertThat(result).hasSize(1);
        PreviousSubmissionDTO only = result.get(0);
        assertThat(only.getSubmissionId()).isEqualTo(2L);
        assertThat(only.getCategory()).isEqualTo("ABO Grouping");
        assertThat(only.getCompletionDate()).isEqualTo("15/01/2025");
    }

    @Test
    void getAvailablePreviousSubmissionCategories_returnsUniqueList() {
        // GIVEN
        PreviousSubmissionDTO submission1 = new PreviousSubmissionDTO(1L, "ABO Grouping", "01/01/2025");
        PreviousSubmissionDTO submission2 = new PreviousSubmissionDTO(2L, "RhD", "02/01/2025");
        PreviousSubmissionDTO submission3 = new PreviousSubmissionDTO(3L, "ABO Grouping", "03/01/2025");

        List<PreviousSubmissionDTO> list = Arrays.asList(submission1, submission2, submission3);

        // WHEN
        List<String> categories = previousSubmissionService.getAvailablePreviousSubmissionCategories(list);

        // THEN
        assertThat(categories).containsExactlyInAnyOrder("ABO Grouping", "RhD");
    }

    private QuestionnaireSubmission buildSubmission(Long id, String categoryName, LocalDateTime completedAt) {
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(id);

        Category category = new Category();
        category.setName(categoryName);
        submission.setCategory(category);

        submission.setSubmissionStatus(SubmissionStatus.COMPLETED);
        submission.setCompletedAt(completedAt);
        submission.setCreatedAt(completedAt.minusDays(1));
        submission.setUpdatedAt(completedAt);

        return submission;
    }
}
