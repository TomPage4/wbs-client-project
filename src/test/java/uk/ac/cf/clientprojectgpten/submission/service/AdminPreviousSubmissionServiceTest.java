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

@ExtendWith(MockitoExtension.class)
class AdminPreviousSubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @Mock
    private PreviousSubmissionService previousSubmissionService;

    @InjectMocks
    private AdminPreviousSubmissionService adminPreviousSubmissionService;

    @Test
    void findPreviousSubmissions_filtersByDateCategoryUserAndEducationAndSortsByIdAscending() {

//        GIVEN
        Hospital hospital = new Hospital();
        hospital.setId(1L);
        when(previousSubmissionService.getCurrentUserHospital()).thenReturn(hospital);

        Category aboCategory = new Category();
        aboCategory.setName("ABO Grouping");

        Category rhesusCategory = new Category();
        rhesusCategory.setName("Rhesus");

        UserAccount firstUser = new UserAccount();
        firstUser.setId(10L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        UserAccount secondUser = new UserAccount();
        secondUser.setId(20L);
        secondUser.setFirstName("Bob");
        secondUser.setLastName("Jones");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(1L);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 5, 10, 0));
        firstSubmission.setCategory(aboCategory);
        firstSubmission.setEducation(false);
        firstSubmission.setUser(firstUser);
        firstSubmission.setHospital(hospital);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setId(2L);
        secondSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 10, 10, 0));
        secondSubmission.setCategory(aboCategory);
        secondSubmission.setEducation(true);
        secondSubmission.setUser(firstUser);
        secondSubmission.setHospital(hospital);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setId(3L);
        thirdSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 7, 10, 0));
        thirdSubmission.setCategory(rhesusCategory);
        thirdSubmission.setEducation(false);
        thirdSubmission.setUser(secondUser);
        thirdSubmission.setHospital(hospital);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                thirdSubmission,
                secondSubmission,
                firstSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        String minDate = LocalDate.of(2024, 1, 5).toString();
        String maxDate = LocalDate.of(2024, 1, 8).toString();
        List<String> categories = Collections.singletonList("ABO Grouping");
        List<Long> userIds = Collections.singletonList(10L);

        List<AdminPreviousSubmissionDTO> result = adminPreviousSubmissionService.findPreviousSubmissions(
                null,
                null,
                minDate,
                maxDate,
                categories,
                userIds
        );

//        THEN
        assertNotNull(result);
        assertEquals(1, result.size());

        AdminPreviousSubmissionDTO dto = result.get(0);
        assertEquals(1L, dto.getSubmissionId());
        assertEquals(10L, dto.getUserId());
        assertEquals("Alice Smith", dto.getUserName());
        assertEquals("ABO Grouping", dto.getCategory());
        assertEquals("05/01/2024", dto.getCompletionDate());
    }

    @Test
    void findPreviousSubmissions_invalidDatesAreIgnoredAndSortedByCompletionDateDescending() {

//        GIVEN
        Hospital hospital = new Hospital();
        hospital.setId(2L);
        when(previousSubmissionService.getCurrentUserHospital()).thenReturn(hospital);

        Category category = new Category();
        category.setName("ABO Grouping");

        UserAccount user = new UserAccount();
        user.setId(30L);
        user.setFirstName("Charlie");
        user.setLastName("Stone");

        QuestionnaireSubmission earlierSubmission = new QuestionnaireSubmission();
        earlierSubmission.setId(5L);
        earlierSubmission.setCompletedAt(LocalDateTime.of(2024, 2, 1, 9, 0));
        earlierSubmission.setCategory(category);
        earlierSubmission.setEducation(false);
        earlierSubmission.setUser(user);
        earlierSubmission.setHospital(hospital);

        QuestionnaireSubmission laterSubmission = new QuestionnaireSubmission();
        laterSubmission.setId(6L);
        laterSubmission.setCompletedAt(LocalDateTime.of(2024, 2, 3, 9, 0));
        laterSubmission.setCategory(category);
        laterSubmission.setEducation(false);
        laterSubmission.setUser(user);
        laterSubmission.setHospital(hospital);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                earlierSubmission,
                laterSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatusAndHospital(
                eq(SubmissionStatus.COMPLETED),
                eq(hospital)
        )).thenReturn(storedSubmissions);

        List<AdminPreviousSubmissionDTO> result = adminPreviousSubmissionService.findPreviousSubmissions(
                "completionDate",
                "desc",
                "not-a-date",
                "also-not-a-date",
                null,
                null
        );

//        THEN
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(6L, result.get(0).getSubmissionId());
        assertEquals(5L, result.get(1).getSubmissionId());
    }

    @Test
    void getAvailablePreviousSubmissionCategories_returnsUniqueNonNullCategoryNames() {

//        GIVEN
        Category aboCategory = new Category();
        aboCategory.setName("ABO Grouping");

        Category rhesusCategory = new Category();
        rhesusCategory.setName("Rhesus");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setCategory(aboCategory);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setCategory(rhesusCategory);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setCategory(aboCategory);

        QuestionnaireSubmission nullCategorySubmission = new QuestionnaireSubmission();
        nullCategorySubmission.setCategory(null);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmission,
                nullCategorySubmission,
                null
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(storedSubmissions);

        List<String> availableCategories = adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories();

//        THEN
        assertNotNull(availableCategories);
        assertEquals(2, availableCategories.size());
        assertEquals("ABO Grouping", availableCategories.get(0));
        assertEquals("Rhesus", availableCategories.get(1));
    }

    @Test
    void getAvailablePreviousSubmissionUsers_returnsUniqueUsersForCurrentHospital() {

//        GIVEN
        Hospital currentHospital = new Hospital();
        currentHospital.setId(1L);

        Hospital otherHospital = new Hospital();
        otherHospital.setId(2L);

        UserAccount firstUser = new UserAccount();
        firstUser.setId(10L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        UserAccount secondUser = new UserAccount();
        secondUser.setId(20L);
        secondUser.setFirstName("Bob");
        secondUser.setLastName("Jones");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setHospital(currentHospital);
        firstSubmission.setUser(firstUser);

        QuestionnaireSubmission duplicateUserSubmission = new QuestionnaireSubmission();
        duplicateUserSubmission.setHospital(currentHospital);
        duplicateUserSubmission.setUser(firstUser);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setHospital(currentHospital);
        secondSubmission.setUser(secondUser);

        QuestionnaireSubmission otherHospitalSubmission = new QuestionnaireSubmission();
        otherHospitalSubmission.setHospital(otherHospital);
        otherHospitalSubmission.setUser(firstUser);

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                duplicateUserSubmission,
                secondSubmission,
                otherHospitalSubmission,
                null
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(storedSubmissions);

        List<UserAccountDTO> availableUsers = adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(currentHospital);

//        THEN
        assertNotNull(availableUsers);
        assertEquals(2, availableUsers.size());

        UserAccountDTO firstUserDto = availableUsers.get(0);
        UserAccountDTO secondUserDto = availableUsers.get(1);

        assertEquals(10L, firstUserDto.getUserId());
        assertEquals("Alice Smith", firstUserDto.getUserName());

        assertEquals(20L, secondUserDto.getUserId());
        assertEquals("Bob Jones", secondUserDto.getUserName());
    }

    @Test
    void getAvailablePreviousSubmissionUsers_returnsEmptyListWhenHospitalIsNull() {

//        GIVEN / WHEN
        List<UserAccountDTO> availableUsers = adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(null);

//        THEN
        assertNotNull(availableUsers);
        assertTrue(availableUsers.isEmpty());
    }
}
