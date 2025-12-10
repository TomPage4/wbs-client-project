package uk.ac.cf.clientprojectgpten.specialcase.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDTO;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSFindSpecialCaseService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSFindSpecialCaseController.class)
class WBSFindSpecialCaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSFindSpecialCaseService wbsFindSpecialCaseService;

    @Test
    @WithMockUser
    void showSpecialCases_populatesModelAndReturnsView() throws Exception {

//        GIVEN
        String sort = "category";
        String direction = "desc";
        List<String> categories = Arrays.asList("ABO Grouping", "Rhesus");
        List<String> specialCaseActiveFilter = Collections.singletonList("true");

        WBSSpecialCaseDTO firstDto = new WBSSpecialCaseDTO();
        WBSSpecialCaseDTO secondDto = new WBSSpecialCaseDTO();
        List<WBSSpecialCaseDTO> specialCases = Arrays.asList(firstDto, secondDto);

        List<String> availableCategories = Arrays.asList("ABO Grouping", "Rhesus", "Other");

//        WHEN
        when(wbsFindSpecialCaseService.findOutcomesWithMultiplePaths(
                eq(sort),
                eq(direction),
                eq(categories),
                eq(specialCaseActiveFilter)
        )).thenReturn(specialCases);

        when(wbsFindSpecialCaseService.getAvailableSpecialCaseCategories(specialCases))
                .thenReturn(availableCategories);

//        THEN
        mockMvc.perform(get("/wbs/special-cases")
                        .param("sort", sort)
                        .param("direction", direction)
                        .param("categories", "ABO Grouping", "Rhesus")
                        .param("specialCaseActive", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/special-cases"))
                .andExpect(model().attribute("specialCases", specialCases))
                .andExpect(model().attribute("sort", sort))
                .andExpect(model().attribute("direction", direction))
                .andExpect(model().attribute("selectedCategories", categories))
                .andExpect(model().attribute("availableCategories", availableCategories))
                .andExpect(model().attribute("specialCaseActive", specialCaseActiveFilter));

        verify(wbsFindSpecialCaseService).findOutcomesWithMultiplePaths(
                sort,
                direction,
                categories,
                specialCaseActiveFilter
        );
        verify(wbsFindSpecialCaseService).getAvailableSpecialCaseCategories(specialCases);
    }
}
