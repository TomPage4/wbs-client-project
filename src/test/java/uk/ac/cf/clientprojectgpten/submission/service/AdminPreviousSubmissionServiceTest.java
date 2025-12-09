package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.AdminPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AdminPreviousSubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @Mock
    private PreviousSubmissionService previousSubmissionService;

    @InjectMocks
    private AdminPreviousSubmissionService adminPreviousSubmissionService;

    @Test
    void findPreviousSubmissions_filtersByDateCategoryAndUserAndSortsByCompletionDateDescending() {

//        GIVEN
        Hospital hospital = new Hospital();
        when(previousSubmissionService.getCurrentUserHospital()).thenReturn(hospital);

        Category aboCategory = new Category();
        aboCategory.setName("ABO Grouping");

        Category rhesusCategory = new Category();
        rhesusCategory.setName("Rhesus");

        UserAccount firstUser = new UserAccount();
        firstUser.setId(1L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        UserAccount secondUser = new UserAccount();
        secondUser.setId(2L);
        secondUser.setFirstName("Bob");
        secondUser.setLastName("Jones");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(10L);
        firstSubmission.setCategory(aboCategory);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 1, 9, 0));
        firstSubmission.setEducation(false);
        firstSubmission.setUser(firstUser);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setId(11L);
        secondSubmission.setCategory(aboCategory);
        secondSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 3, 10, 0));
        secondSubmission.setEducation(false);
        secondSubmission.setUser(firstUser);

        QuestionnaireSubmission thirdSubmissionDifferentCategory = new QuestionnaireSubmission();
        thirdSubmissionDifferentCategory.setId(12L);
        thirdSubmissionDifferentCategory.setCategory(rhesusCategory);
        thirdSubmissionDifferentCategory.setCompletedAt(LocalDateTime.of(2024, 1, 2, 9, 0));
        thirdSubmissionDifferentCategory.setEducation(false);
        thirdSubmissionDifferentCategory.setUser(firstUser);

        QuestionnaireSubmission educationSubmission = new QuestionnaireSubmission();
        educationSubmission.setId(13L);
        educationSubmission.setCategory(aboCategory);
        educationSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 4, 9, 0));
        educationSubmission.setEducation(true);
        educationSubmission.setUser(firstUser);

        QuestionnaireSubmission differentUserSubmission = new QuestionnaireSubmission();
        differentUserSubmission.setId(14L);
        differentUserSubmission.setCategory(aboCategory);
        differentUserSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 3, 9, 0));
        differentUserSubmission.setEducation(false);
        differentUserSubmission.setUser(secondUser);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmissionDifferentCategory,
                educationSubmission,
                differentUserSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        String minDate = LocalDate.of(2024, 1, 1).toString();
        String maxDate = LocalDate.of(2024, 1, 4).toString();
        List<String> categories = Collections.singletonList("ABO Grouping");
        List<Long> userIds = Collections.singletonList(1L);

        List<AdminPreviousSubmissionDTO> result = adminPreviousSubmissionService.findPreviousSubmissions(
                "completionDate",
                "desc",
                minDate,
                maxDate,
                categories,
                userIds
        );

//       THEN
        assertNotNull(result);
        assertEquals(2, result.size());

        AdminPreviousSubmissionDTO firstResult = result.get(0);
        AdminPreviousSubmissionDTO secondResult = result.get(1);

        assertEquals(11L, firstResult.getSubmissionId());
        assertEquals(1L, firstResult.getUserId());
        assertEquals("Alice Smith", firstResult.getUserName());
        assertEquals("ABO Grouping", firstResult.getCategory());
        assertEquals("03/01/2024", firstResult.getCompletionDate());

        assertEquals(10L, secondResult.getSubmissionId());
        assertEquals(1L, secondResult.getUserId());
        assertEquals("Alice Smith", secondResult.getUserName());
        assertEquals("ABO Grouping", secondResult.getCategory());
        assertEquals("01/01/2024", secondResult.getCompletionDate());

        verify(previousSubmissionService).getCurrentUserHospital();
        verify(questionnaireSubmissionRepository).findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        );
    }

    @Test
    void findPreviousSubmissions_invalidDatesAndEmptyFiltersReturnAllNonEducationSubmissionsSortedById() {

//        GIVEN
        Hospital hospital = new Hospital();
        when(previousSubmissionService.getCurrentUserHospital()).thenReturn(hospital);

        Category category = new Category();
        category.setName("ABO Grouping");

        UserAccount firstUser = new UserAccount();
        firstUser.setId(1L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(5L);
        firstSubmission.setCategory(category);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 2, 1, 9, 0));
        firstSubmission.setEducation(false);
        firstSubmission.setUser(firstUser);

        QuestionnaireSubmission secondSubmissionEducation = new QuestionnaireSubmission();
        secondSubmissionEducation.setId(6L);
        secondSubmissionEducation.setCategory(category);
        secondSubmissionEducation.setCompletedAt(LocalDateTime.of(2024, 2, 2, 9, 0));
        secondSubmissionEducation.setEducation(true);
        secondSubmissionEducation.setUser(firstUser);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setId(7L);
        thirdSubmission.setCategory(category);
        thirdSubmission.setCompletedAt(LocalDateTime.of(2024, 2, 3, 9, 0));
        thirdSubmission.setEducation(false);
        thirdSubmission.setUser(firstUser);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                secondSubmissionEducation,
                firstSubmission,
                thirdSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        List<AdminPreviousSubmissionDTO> result = adminPreviousSubmissionService.findPreviousSubmissions(
                null,
                null,
                "not-a-date",
                "also-not-a-date",
                null,
                null
        );

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(5L, result.get(0).getSubmissionId());
        assertEquals(7L, result.get(1).getSubmissionId());
    }

    @Test
    void getAvailablePreviousSubmissionCategories_ignoresNullsAndDuplicates() {

//        GIVEN
        AdminPreviousSubmissionDTO firstDto = new AdminPreviousSubmissionDTO();
        firstDto.setCategory("ABO Grouping");

        AdminPreviousSubmissionDTO secondDto = new AdminPreviousSubmissionDTO();
        secondDto.setCategory("Rhesus");

        AdminPreviousSubmissionDTO thirdDtoDuplicate = new AdminPreviousSubmissionDTO();
        thirdDtoDuplicate.setCategory("ABO Grouping");

        AdminPreviousSubmissionDTO nullCategoryDto = new AdminPreviousSubmissionDTO();
        nullCategoryDto.setCategory(null);

        List<AdminPreviousSubmissionDTO> previousSubmissions = Arrays.asList(
                firstDto,
                secondDto,
                thirdDtoDuplicate,
                nullCategoryDto,
                null
        );

//        WHEN
        List<String> availableCategories = adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories(previousSubmissions);

//        THEN
        assertNotNull(availableCategories);
        assertEquals(2, availableCategories.size());
        assertEquals("ABO Grouping", availableCategories.get(0));
        assertEquals("Rhesus", availableCategories.get(1));
    }

    @Test
    void getAvailablePreviousSubmissionCategories_nullInputReturnsEmptyList() {

//        GIVEN / WHEN
        List<String> availableCategories = adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories(null);

//        THEN
        assertNotNull(availableCategories);
        assertTrue(availableCategories.isEmpty());
    }

    @Test
    void getAvailablePreviousSubmissionUsers_buildsDistinctUserAccountDtoList() {

//        GIVEN
        AdminPreviousSubmissionDTO firstDto = new AdminPreviousSubmissionDTO();
        firstDto.setUserId(1L);
        firstDto.setUserName("Alice Smith");

        AdminPreviousSubmissionDTO secondDto = new AdminPreviousSubmissionDTO();
        secondDto.setUserId(2L);
        secondDto.setUserName("Bob Jones");

        AdminPreviousSubmissionDTO thirdDtoDuplicateUser = new AdminPreviousSubmissionDTO();
        thirdDtoDuplicateUser.setUserId(1L);
        thirdDtoDuplicateUser.setUserName("Alice Smith");

        AdminPreviousSubmissionDTO nullUserDto = new AdminPreviousSubmissionDTO();
        nullUserDto.setUserId(null);
        nullUserDto.setUserName("Nobody");

        List<AdminPreviousSubmissionDTO> previousSubmissions = Arrays.asList(
                firstDto,
                secondDto,
                thirdDtoDuplicateUser,
                nullUserDto,
                null
        );

//        WHEN
        List<UserAccountDTO> availableUsers = adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(previousSubmissions);

//        THEN
        assertNotNull(availableUsers);
        assertEquals(2, availableUsers.size());
        UserAccountDTO firstUserDto = availableUsers.get(0);
        UserAccountDTO secondUserDto = availableUsers.get(1);
        assertEquals(1L, firstUserDto.getUserId());
        assertEquals("Alice Smith", firstUserDto.getUserName());
        assertEquals(2L, secondUserDto.getUserId());
        assertEquals("Bob Jones", secondUserDto.getUserName());
    }

    @Test
    void getAvailablePreviousSubmissionUsers_nullInputReturnsEmptyList() {

//        GIVEN / WHEN
        List<UserAccountDTO> availableUsers = adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(null);

//        THEN
        assertNotNull(availableUsers);
        assertTrue(availableUsers.isEmpty());
    }
}
