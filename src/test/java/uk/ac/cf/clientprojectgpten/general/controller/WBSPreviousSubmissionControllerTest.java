package uk.ac.cf.clientprojectgpten.submission.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.hospital.DTO.HospitalAccountDTO;
import uk.ac.cf.clientprojectgpten.submission.dto.WBSPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.WBSPreviousSubmissionService;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSPreviousSubmissionController.class)
class WBSPreviousSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSPreviousSubmissionService wbsPreviousSubmissionService;

    @Test
    @WithMockUser
    void wbsShowPreviousSubmissions_populatesModelAndReturnsView() throws Exception {
        // GIVEN filter parameters and service data WHEN GET /wbs/submissions is called THEN the model is populated with submissions filters and available options and the prev-submissions view is returned

        String sort = "category";
        String direction = "desc";
        String minDate = "2024-01-01";
        String maxDate = "2024-12-31";
        List<String> categories = Arrays.asList("ABO Grouping", "Rhesus");
        List<Long> userIds = Arrays.asList(1L, 2L);
        List<Long> hospitalIds = Collections.singletonList(10L);

        WBSPreviousSubmissionDTO firstSubmissionDto = new WBSPreviousSubmissionDTO();
        WBSPreviousSubmissionDTO secondSubmissionDto = new WBSPreviousSubmissionDTO();
        List<WBSPreviousSubmissionDTO> previousSubmissions = Arrays.asList(firstSubmissionDto, secondSubmissionDto);

        List<String> availableCategories = Arrays.asList("ABO Grouping", "Rhesus", "Other");
        List<UserAccountDTO> availableUsers = Collections.singletonList(new UserAccountDTO(1L, "Alice Smith"));
        List<HospitalAccountDTO> availableHospitals = Collections.singletonList(new HospitalAccountDTO(10L, "Cardiff Hospital"));

        when(wbsPreviousSubmissionService.findPreviousSubmissions(
                eq(sort),
                eq(direction),
                eq(minDate),
                eq(maxDate),
                eq(categories),
                eq(userIds),
                eq(hospitalIds)
        )).thenReturn(previousSubmissions);

        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionCategories())
                .thenReturn(availableCategories);
        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionUsers())
                .thenReturn(availableUsers);
        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionHospitals())
                .thenReturn(availableHospitals);

        mockMvc.perform(get("/wbs/submissions")
                        .param("sort", sort)
                        .param("direction", direction)
                        .param("minDate", minDate)
                        .param("maxDate", maxDate)
                        .param("categories", "ABO Grouping", "Rhesus")
                        .param("users", "1", "2")
                        .param("hospitals", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", sort))
                .andExpect(model().attribute("direction", direction))
                .andExpect(model().attribute("minDate", minDate))
                .andExpect(model().attribute("maxDate", maxDate))
                .andExpect(model().attribute("selectedCategories", categories))
                .andExpect(model().attribute("selectedUsers", userIds))
                .andExpect(model().attribute("selectedHospitals", hospitalIds))
                .andExpect(model().attribute("availableCategories", availableCategories))
                .andExpect(model().attribute("availableUsers", availableUsers))
                .andExpect(model().attribute("availableHospitals", availableHospitals));

        verify(wbsPreviousSubmissionService).findPreviousSubmissions(
                sort,
                direction,
                minDate,
                maxDate,
                categories,
                userIds,
                hospitalIds
        );
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionCategories();
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionUsers();
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionHospitals();
    }

    @Test
    @WithMockUser
    void wbsShowPreviousSubmissions_worksWithMissingOptionalParameters() throws Exception {
        // GIVEN only direction is provided WHEN GET /wbs/submissions is called THEN nulls are passed for missing filters and the view is returned

        String direction = "asc";

        List<WBSPreviousSubmissionDTO> previousSubmissions = Collections.emptyList();
        List<String> availableCategories = Collections.emptyList();
        List<UserAccountDTO> availableUsers = Collections.emptyList();
        List<HospitalAccountDTO> availableHospitals = Collections.emptyList();

        when(wbsPreviousSubmissionService.findPreviousSubmissions(
                eq(null),
                eq(direction),
                eq(null),
                eq(null),
                eq(null),
                eq(null),
                eq(null)
        )).thenReturn(previousSubmissions);

        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionCategories())
                .thenReturn(availableCategories);
        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionUsers())
                .thenReturn(availableUsers);
        when(wbsPreviousSubmissionService.getAvailablePreviousSubmissionHospitals())
                .thenReturn(availableHospitals);

        mockMvc.perform(get("/wbs/submissions")
                        .param("direction", direction))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", (String) null))
                .andExpect(model().attribute("direction", direction))
                .andExpect(model().attribute("minDate", (String) null))
                .andExpect(model().attribute("maxDate", (String) null))
                .andExpect(model().attribute("selectedCategories", (List<String>) null))
                .andExpect(model().attribute("selectedUsers", (List<Long>) null))
                .andExpect(model().attribute("selectedHospitals", (List<Long>) null))
                .andExpect(model().attribute("availableCategories", availableCategories))
                .andExpect(model().attribute("availableUsers", availableUsers))
                .andExpect(model().attribute("availableHospitals", availableHospitals));

        verify(wbsPreviousSubmissionService).findPreviousSubmissions(
                null,
                direction,
                null,
                null,
                null,
                null,
                null
        );
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionCategories();
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionUsers();
        verify(wbsPreviousSubmissionService).getAvailablePreviousSubmissionHospitals();
    }
}
