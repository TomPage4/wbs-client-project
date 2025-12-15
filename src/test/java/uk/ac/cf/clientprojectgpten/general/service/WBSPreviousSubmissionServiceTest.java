package uk.ac.cf.clientprojectgpten.submission.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.hospital.dto.HospitalAccountDTO;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.submission.dto.WBSPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.model.SubmissionStatus;
import uk.ac.cf.clientprojectgpten.submission.repository.QuestionnaireSubmissionRepository;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WBSPreviousSubmissionServiceTest {

    @Mock
    private QuestionnaireSubmissionRepository questionnaireSubmissionRepository;

    @InjectMocks
    private WBSPreviousSubmissionService wbsPreviousSubmissionService;

    @Test
    void findPreviousSubmissions_appliesFiltersAndBuildsDtos() {

//        GIVEN
        Category aboCategory = new Category();
        aboCategory.setId(1L);
        aboCategory.setName("ABO Grouping");

        Category rhesusCategory = new Category();
        rhesusCategory.setId(2L);
        rhesusCategory.setName("Rhesus");

        Hospital firstHospital = new Hospital();
        firstHospital.setId(10L);
        firstHospital.setName("Cardiff Hospital");

        Hospital secondHospital = new Hospital();
        secondHospital.setId(20L);
        secondHospital.setName("Swansea Hospital");

        UserAccount firstUser = new UserAccount();
        firstUser.setId(100L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        UserAccount secondUser = new UserAccount();
        secondUser.setId(200L);
        secondUser.setFirstName("Bob");
        secondUser.setLastName("Jones");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setId(1000L);
        firstSubmission.setCategory(aboCategory);
        firstSubmission.setUser(firstUser);
        firstSubmission.setHospital(firstHospital);
        firstSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 10, 10, 0));
        firstSubmission.setEducation(false);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setId(2000L);
        secondSubmission.setCategory(rhesusCategory);
        secondSubmission.setUser(secondUser);
        secondSubmission.setHospital(secondHospital);
        secondSubmission.setCompletedAt(LocalDateTime.of(2024, 2, 15, 12, 0));
        secondSubmission.setEducation(false);

        QuestionnaireSubmission educationSubmission = new QuestionnaireSubmission();
        educationSubmission.setId(3000L);
        educationSubmission.setCategory(aboCategory);
        educationSubmission.setUser(firstUser);
        educationSubmission.setHospital(firstHospital);
        educationSubmission.setCompletedAt(LocalDateTime.of(2024, 1, 20, 9, 0));
        educationSubmission.setEducation(true);

        List<QuestionnaireSubmission> storedSubmissions = new ArrayList<>();
        storedSubmissions.add(firstSubmission);
        storedSubmissions.add(secondSubmission);
        storedSubmissions.add(educationSubmission);

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(storedSubmissions);

        String sortBy = "category";
        String direction = "asc";
        String minDate = "2024-01-01";
        String maxDate = "2024-12-31";
        List<String> categories = Collections.singletonList("ABO Grouping");
        List<Long> userIds = Collections.singletonList(100L);
        List<Long> hospitalIds = Collections.singletonList(10L);

        List<WBSPreviousSubmissionDTO> result = wbsPreviousSubmissionService.findPreviousSubmissions(
                sortBy,
                direction,
                minDate,
                maxDate,
                categories,
                userIds,
                hospitalIds
        );

//        THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        WBSPreviousSubmissionDTO dto = result.get(0);
        assertEquals(1000L, dto.getSubmissionId());
        assertEquals(100L, dto.getUserId());
        assertEquals("Alice Smith", dto.getUserName());
        assertEquals(10L, dto.getHospitalId());
        assertEquals("Cardiff Hospital", dto.getHospitalName());
        assertEquals("ABO Grouping", dto.getCategory());
        assertEquals("10/01/2024", dto.getCompletionDate());
        verify(questionnaireSubmissionRepository).findBySubmissionStatus(SubmissionStatus.COMPLETED);
    }

    @Test
    void getAvailablePreviousSubmissionCategories_returnsDistinctCategoryNames() {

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

        List<QuestionnaireSubmission> storedSubmissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(storedSubmissions);

        List<String> categories = wbsPreviousSubmissionService.getAvailablePreviousSubmissionCategories();

//        THEN
        assertNotNull(categories);
        assertEquals(2, categories.size());
        assertTrue(categories.contains("ABO Grouping"));
        assertTrue(categories.contains("Rhesus"));

        verify(questionnaireSubmissionRepository).findBySubmissionStatus(SubmissionStatus.COMPLETED);
    }

    @Test
    void getAvailablePreviousSubmissionUsers_returnsDistinctUsers() {

//        GIVEN
        UserAccount firstUser = new UserAccount();
        firstUser.setId(1L);
        firstUser.setFirstName("Alice");
        firstUser.setLastName("Smith");

        UserAccount secondUser = new UserAccount();
        secondUser.setId(2L);
        secondUser.setFirstName("Bob");
        secondUser.setLastName("Jones");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setUser(firstUser);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setUser(secondUser);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setUser(firstUser);

        List<QuestionnaireSubmission> submissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(submissions);
        List<UserAccountDTO> users = wbsPreviousSubmissionService.getAvailablePreviousSubmissionUsers();

//        THEN
        assertNotNull(users);
        assertEquals(2, users.size());
        UserAccountDTO firstDto = users.get(0);
        UserAccountDTO secondDto = users.get(1);
        List<Long> ids = Arrays.asList(firstDto.getUserId(), secondDto.getUserId());
        assertTrue(ids.contains(1L));
        assertTrue(ids.contains(2L));

        verify(questionnaireSubmissionRepository).findBySubmissionStatus(SubmissionStatus.COMPLETED);
    }

    @Test
    void getAvailablePreviousSubmissionHospitals_returnsDistinctHospitals() {

//        GIVEN
        Hospital firstHospital = new Hospital();
        firstHospital.setId(10L);
        firstHospital.setName("Cardiff Hospital");

        Hospital secondHospital = new Hospital();
        secondHospital.setId(20L);
        secondHospital.setName("Swansea Hospital");

        QuestionnaireSubmission firstSubmission = new QuestionnaireSubmission();
        firstSubmission.setHospital(firstHospital);

        QuestionnaireSubmission secondSubmission = new QuestionnaireSubmission();
        secondSubmission.setHospital(secondHospital);

        QuestionnaireSubmission thirdSubmission = new QuestionnaireSubmission();
        thirdSubmission.setHospital(firstHospital);

        List<QuestionnaireSubmission> submissions = Arrays.asList(
                firstSubmission,
                secondSubmission,
                thirdSubmission
        );

//        WHEN
        when(questionnaireSubmissionRepository.findBySubmissionStatus(SubmissionStatus.COMPLETED))
                .thenReturn(submissions);
        List<HospitalAccountDTO> hospitals = wbsPreviousSubmissionService.getAvailablePreviousSubmissionHospitals();

//        THEN
        assertNotNull(hospitals);
        assertEquals(2, hospitals.size());

        HospitalAccountDTO firstDto = hospitals.get(0);
        HospitalAccountDTO secondDto = hospitals.get(1);

        List<Long> ids = Arrays.asList(firstDto.getHospitalId(), secondDto.getHospitalId());
        assertTrue(ids.contains(10L));
        assertTrue(ids.contains(20L));

        verify(questionnaireSubmissionRepository).findBySubmissionStatus(SubmissionStatus.COMPLETED);
    }
}
