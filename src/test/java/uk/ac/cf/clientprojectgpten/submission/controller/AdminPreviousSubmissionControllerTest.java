package uk.ac.cf.clientprojectgpten.submission.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.submission.dto.AdminPreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.AdminPreviousSubmissionService;
import uk.ac.cf.clientprojectgpten.user.dto.UserAccountDTO;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminPreviousSubmissionController.class)
class AdminPreviousSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminPreviousSubmissionService adminPreviousSubmissionService;

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void adminShowPreviousSubmissions_withParametersPopulatesModelAndReturnsView() throws Exception {

//        GIVEN
        String sort = "category";
        String direction = "desc";
        String minDate = "2024-01-01";
        String maxDate = "2024-01-31";
        List<String> categories = Arrays.asList("ABO Grouping", "Rhesus");
        List<Long> userIds = Arrays.asList(1L, 2L);

        AdminPreviousSubmissionDTO firstSubmissionDto = new AdminPreviousSubmissionDTO();
        firstSubmissionDto.setSubmissionId(10L);
        firstSubmissionDto.setUserId(1L);
        firstSubmissionDto.setUserName("Alice Smith");
        firstSubmissionDto.setCategory("ABO Grouping");
        firstSubmissionDto.setCompletionDate("01/01/2024");

        AdminPreviousSubmissionDTO secondSubmissionDto = new AdminPreviousSubmissionDTO();
        secondSubmissionDto.setSubmissionId(11L);
        secondSubmissionDto.setUserId(2L);
        secondSubmissionDto.setUserName("Bob Jones");
        secondSubmissionDto.setCategory("Rhesus");
        secondSubmissionDto.setCompletionDate("02/01/2024");

        List<AdminPreviousSubmissionDTO> previousSubmissions = Arrays.asList(
                firstSubmissionDto,
                secondSubmissionDto
        );

        List<String> availableCategories = Collections.singletonList("ABO Grouping");
        List<UserAccountDTO> availableUsers = Collections.singletonList(new UserAccountDTO(1L, "Alice Smith"));

//        WHEN
        when(adminPreviousSubmissionService.findPreviousSubmissions(
                eq(sort),
                eq(direction),
                eq(minDate),
                eq(maxDate),
                eq(categories),
                eq(userIds)
        )).thenReturn(previousSubmissions);

        when(adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories(previousSubmissions))
                .thenReturn(availableCategories);

        when(adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(previousSubmissions))
                .thenReturn(availableUsers);

//        THEN
        mockMvc.perform(get("/admin/submissions")
                        .param("sort", sort)
                        .param("direction", direction)
                        .param("minDate", minDate)
                        .param("maxDate", maxDate)
                        .param("categories", "ABO Grouping", "Rhesus")
                        .param("userIds", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", sort))
                .andExpect(model().attribute("direction", direction))
                .andExpect(model().attribute("minDate", minDate))
                .andExpect(model().attribute("maxDate", maxDate))
                .andExpect(model().attribute("selectedCategories", categories))
                .andExpect(model().attribute("selectedUsers", userIds))
                .andExpect(model().attribute("availableCategories", availableCategories))
                .andExpect(model().attribute("availableUsers", availableUsers));

        verify(adminPreviousSubmissionService).findPreviousSubmissions(
                eq(sort),
                eq(direction),
                eq(minDate),
                eq(maxDate),
                eq(categories),
                eq(userIds)
        );

        verify(adminPreviousSubmissionService).getAvailablePreviousSubmissionCategories(previousSubmissions);
        verify(adminPreviousSubmissionService).getAvailablePreviousSubmissionUsers(previousSubmissions);
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void adminShowPreviousSubmissions_withoutParametersUsesDefaultsAndReturnsView() throws Exception {

//        GIVEN
        List<AdminPreviousSubmissionDTO> previousSubmissions = Collections.emptyList();
        List<String> availableCategories = Collections.emptyList();
        List<UserAccountDTO> availableUsers = Collections.emptyList();

//        WHEN
        when(adminPreviousSubmissionService.findPreviousSubmissions(
                eq(null),
                eq("asc"),
                eq(null),
                eq(null),
                eq(null),
                eq(null)
        )).thenReturn(previousSubmissions);

        when(adminPreviousSubmissionService.getAvailablePreviousSubmissionCategories(previousSubmissions))
                .thenReturn(availableCategories);

        when(adminPreviousSubmissionService.getAvailablePreviousSubmissionUsers(previousSubmissions))
                .thenReturn(availableUsers);

//        THEN
        mockMvc.perform(get("/admin/submissions"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", (String) null))
                .andExpect(model().attribute("direction", "asc"))
                .andExpect(model().attribute("minDate", (String) null))
                .andExpect(model().attribute("maxDate", (String) null))
                .andExpect(model().attribute("selectedCategories", (List<String>) null))
                .andExpect(model().attribute("selectedUsers", (List<Long>) null))
                .andExpect(model().attribute("availableCategories", availableCategories))
                .andExpect(model().attribute("availableUsers", availableUsers));

        verify(adminPreviousSubmissionService).findPreviousSubmissions(
                eq(null),
                eq("asc"),
                eq(null),
                eq(null),
                eq(null),
                eq(null)
        );

        verify(adminPreviousSubmissionService).getAvailablePreviousSubmissionCategories(previousSubmissions);
        verify(adminPreviousSubmissionService).getAvailablePreviousSubmissionUsers(previousSubmissions);
    }
}
