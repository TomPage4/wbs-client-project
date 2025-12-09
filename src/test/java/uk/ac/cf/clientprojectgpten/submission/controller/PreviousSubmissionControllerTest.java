package uk.ac.cf.clientprojectgpten.submission.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import uk.ac.cf.clientprojectgpten.submission.dto.PreviousSubmissionDTO;
import uk.ac.cf.clientprojectgpten.submission.service.PreviousSubmissionService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PreviousSubmissionController.class)
class PreviousSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PreviousSubmissionService previousSubmissionService;

    @Test
    @WithMockUser
    void showPreviousSubmissions_populatesModelAndReturnsView() throws Exception {

//        GIVEN
        String sort = "category";
        String direction = "desc";
        String minDate = "2024-01-01";
        String maxDate = "2024-01-31";
        List<String> selectedCategories = Arrays.asList("ABO Grouping", "Rhesus");

        PreviousSubmissionDTO firstSubmissionDto = new PreviousSubmissionDTO();
        firstSubmissionDto.setSubmissionId(1L);
        firstSubmissionDto.setCategory("ABO Grouping");
        firstSubmissionDto.setCompletionDate("01/01/2024");

        PreviousSubmissionDTO secondSubmissionDto = new PreviousSubmissionDTO();
        secondSubmissionDto.setSubmissionId(2L);
        secondSubmissionDto.setCategory("Rhesus");
        secondSubmissionDto.setCompletionDate("02/01/2024");

        List<PreviousSubmissionDTO> previousSubmissions = Arrays.asList(firstSubmissionDto, secondSubmissionDto);
        List<String> availableCategories = Collections.singletonList("ABO Grouping");

//        WHEN
        when(previousSubmissionService.findPreviousSubmissions(
                eq(sort),
                eq(direction),
                eq(minDate),
                eq(maxDate),
                eq(selectedCategories)
        )).thenReturn(previousSubmissions);

        when(previousSubmissionService.getAvailablePreviousSubmissionCategories(
                eq(previousSubmissions)
        )).thenReturn(availableCategories);

        mockMvc.perform(get("/submissions")
                        .param("sort", sort)
                        .param("direction", direction)
                        .param("minDate", minDate)
                        .param("maxDate", maxDate)
                        .param("categories", "ABO Grouping", "Rhesus"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", sort))
                .andExpect(model().attribute("direction", direction))
                .andExpect(model().attribute("minDate", minDate))
                .andExpect(model().attribute("maxDate", maxDate))
                .andExpect(model().attribute("selectedCategories", selectedCategories))
                .andExpect(model().attribute("availableCategories", availableCategories));

//        THEN
        verify(previousSubmissionService).findPreviousSubmissions(
                eq(sort),
                eq(direction),
                eq(minDate),
                eq(maxDate),
                eq(selectedCategories)
        );

        verify(previousSubmissionService).getAvailablePreviousSubmissionCategories(
                eq(previousSubmissions)
        );
    }

    @Test
    @WithMockUser
    void showPreviousSubmissions_worksWithDefaultAndMissingParameters() throws Exception {

//        GIVEN
        List<PreviousSubmissionDTO> previousSubmissions = Collections.emptyList();
        List<String> availableCategories = Collections.emptyList();

//        WHEN
        when(previousSubmissionService.findPreviousSubmissions(
                eq(null),
                eq("asc"),
                eq(null),
                eq(null),
                eq(null)
        )).thenReturn(previousSubmissions);

        when(previousSubmissionService.getAvailablePreviousSubmissionCategories(
                eq(previousSubmissions)
        )).thenReturn(availableCategories);

        mockMvc.perform(get("/submissions"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/prev-submissions"))
                .andExpect(model().attribute("previousSubmissions", previousSubmissions))
                .andExpect(model().attribute("sort", (String) null))
                .andExpect(model().attribute("direction", "asc"))
                .andExpect(model().attribute("minDate", (String) null))
                .andExpect(model().attribute("maxDate", (String) null))
                .andExpect(model().attribute("selectedCategories", (List<String>) null))
                .andExpect(model().attribute("availableCategories", availableCategories));

//        THEN
        verify(previousSubmissionService).findPreviousSubmissions(
                eq(null),
                eq("asc"),
                eq(null),
                eq(null),
                eq(null)
        );

        verify(previousSubmissionService).getAvailablePreviousSubmissionCategories(
                eq(previousSubmissions)
        );
    }
}
