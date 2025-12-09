package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.PreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
import uk.ac.cf.clientprojectgpten.user.security.CustomUserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreviousSubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    private PreviousSubmissionService previousSubmissionService;

    @BeforeEach
    void setUp() {
        previousSubmissionService = Mockito.spy(new PreviousSubmissionService(questionnaireSubmissionRepository));
        SecurityContextHolder.clearContext();
    }

    @Test
    void findPreviousSubmissions_noFilters_returnsNonEducationSubmissionsSortedByIdAscending() {

        //        GIVEN
        Hospital hospital = new Hospital();
        doReturn(hospital).when(previousSubmissionService).getCurrentUserHospital();

        Category category = new Category();
        category.setName("ABO Grouping");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(1L);
        firstSubmission.setCategory(category);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 1, 10, 0));
        firstSubmission.setEducation(false);

        QuestionnaireSubmission secondSubmissionEducation = new QuestionnaireSubmission();
        secondSubmissionEducation.setId(2L);
        secondSubmissionEducation.setCategory(category);
        secondSubmissionEducation.setCompletedAt(LocalDateTime.of(2024, 1, 2, 10, 0));
        secondSubmissionEducation.setEducation(true);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setId(3L);
        thirdSubmission.setCategory(category);
        thirdSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 3, 10, 0));
        thirdSubmission.setEducation(false);

        List<QuestionnaireSubmission> storedSubmissions = new ArrayList<>();
        storedSubmissions.add(thirdSubmission);
        storedSubmissions.add(secondSubmissionEducation);
        storedSubmissions.add(firstSubmission);

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        List<PreviousSubmissionDTO> result = previousSubmissionService.findPreviousSubmissions(
                null,
                null,
                null,
                null,
                null
        );

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).getSubmissionId());
        assertEquals("ABO Grouping", result.get(0).getCategory());
        assertEquals("01/01/2024", result.get(0).getCompletionDate());

        assertEquals(3L, result.get(1).getSubmissionId());
        assertEquals("ABO Grouping", result.get(1).getCategory());
        assertEquals("03/01/2024", result.get(1).getCompletionDate());
    }

    @Test
    void findPreviousSubmissions_filtersByDateAndCategoryAndSortsByCompletionDateDescending() {

//        GIVEN
        Hospital hospital = new Hospital();
        doReturn(hospital).when(previousSubmissionService).getCurrentUserHospital();

        Category aboCategory = new Category();
        aboCategory.setName("ABO Grouping");

        Category rhesusCategory = new Category();
        rhesusCategory.setName("Rhesus");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(1L);
        firstSubmission.setCategory(aboCategory);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 1, 9, 0));
        firstSubmission.setEducation(false);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setId(2L);
        secondSubmission.setCategory(aboCategory);
        secondSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 2, 9, 0));
        secondSubmission.setEducation(false);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setId(3L);
        thirdSubmission.setCategory(rhesusCategory);
        thirdSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 3, 9, 0));
        thirdSubmission.setEducation(false);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        String minDate = LocalDate.of(2024, 1, 2).toString();
        String maxDate = LocalDate.of(2024, 1, 3).toString();
        List<String> categories = Collections.singletonList("ABO Grouping");

        List<PreviousSubmissionDTO> result = previousSubmissionService.findPreviousSubmissions(
                "completionDate",
                "desc",
                minDate,
                maxDate,
                categories
        );

//        THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        PreviousSubmissionDTO dto = result.get(0);
        assertEquals(2L, dto.getSubmissionId());
        assertEquals("ABO Grouping", dto.getCategory());
        assertEquals("02/01/2024", dto.getCompletionDate());
    }

    @Test
    void findPreviousSubmissions_invalidDateStringsAreIgnored() {

//       GIVEN
        Hospital hospital = new Hospital();
        doReturn(hospital).when(previousSubmissionService).getCurrentUserHospital();

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(10L);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 5, 10, 10, 0));
        firstSubmission.setEducation(false);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setId(11L);
        secondSubmission.setCompletedAt(LocalDateTime.of(2024, 5, 11, 10, 0));
        secondSubmission.setEducation(false);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                secondSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        List<PreviousSubmissionDTO> result = previousSubmissionService.findPreviousSubmissions(
                null,
                null,
                "not-a-date",
                "also-not-a-date",
                null
        );

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getAvailablePreviousSubmissionCategories_ignoresNullsAndDuplicates() {

//        GIVEN
        PreviousSubmissionDTO firstDto = new PreviousSubmissionDTO();
        firstDto.setCategory("ABO Grouping");

        PreviousSubmissionDTO secondDto = new PreviousSubmissionDTO();
        secondDto.setCategory("Rhesus");

        PreviousSubmissionDTO thirdDto = new PreviousSubmissionDTO();
        thirdDto.setCategory("ABO Grouping");

        PreviousSubmissionDTO nullCategoryDto = new PreviousSubmissionDTO();
        nullCategoryDto.setCategory(null);

        List<PreviousSubmissionDTO> previousSubmissions = Arrays.asList(
                firstDto,
                secondDto,
                thirdDto,
                nullCategoryDto,
                null
        );

//        WHEN
        List<String> availableCategories = previousSubmissionService.getAvailablePreviousSubmissionCategories(previousSubmissions);

//        THEN
        assertNotNull(availableCategories);
        assertEquals(2, availableCategories.size());
        assertEquals("ABO Grouping", availableCategories.get(0));
        assertEquals("Rhesus", availableCategories.get(1));
    }

    @Test
    void getAvailablePreviousSubmissionCategories_nullInputReturnsEmptyList() {

//        GIVEN / WHEN
        List<String> availableCategories = previousSubmissionService.getAvailablePreviousSubmissionCategories(null);

//        THEN
        assertNotNull(availableCategories);
        assertTrue(availableCategories.isEmpty());
    }

    @Test
    void getCurrentUserHospital_returnsHospitalForAuthenticatedCustomUserDetails() {

//        GIVEN
        Hospital hospital = new Hospital();
        UserAccount userAccount = new UserAccount();
        userAccount.setHospital(hospital);

        CustomUserDetails customUserDetails = Mockito.mock(CustomUserDetails.class);
        when(customUserDetails.getUser()).thenReturn(userAccount);

        TestingAuthenticationToken authenticationToken =
                new TestingAuthenticationToken(customUserDetails, null);
        authenticationToken.setAuthenticated(true);

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authenticationToken);
        SecurityContextHolder.setContext(securityContext);
        PreviousSubmissionService plainService = new PreviousSubmissionService(questionnaireSubmissionRepository);

//        WHEN
        Hospital result = plainService.getCurrentUserHospital();

//        THEN
        assertNotNull(result);
        assertSame(hospital, result);
    }

    @Test
    void getCurrentUserHospital_returnsNullWhenNoAuthentication() {

//        GIVEN
        SecurityContextHolder.clearContext();
        PreviousSubmissionService plainService = new PreviousSubmissionService(questionnaireSubmissionRepository);

//        WHEN
        Hospital result = plainService.getCurrentUserHospital();

//      THEN
        assertNull(result);
    }
}
