package uk.ac.cf.clientprojectgpten.specialcase.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.outcome.model.Outcome;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSQuestionRouteViewDTO;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.model.SpecialCase;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSNewEditSpecialCaseService;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSSpecialCaseDetailsService;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSNewEditSpecialCaseController.class)
class WBSNewEditSpecialCaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSNewEditSpecialCaseService wbsNewEditSpecialCaseService;

    @MockitoBean
    private WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void newSpecialCase_populatesModelWithRouteAndReturnsNewView() throws Exception {

        // GIVEN
        Long outcomeId = 10L;
        int routeIndex = 0;

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setQuestions(Arrays.asList("Q1", "Q2"));
        route.setExpectedAnswers(Arrays.asList(true, false));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setCategoryName("ABO Grouping");
        detail.setRoutes(Collections.singletonList(route));

        // WHEN
        when(wbsNewEditSpecialCaseService.getSpecialCaseDetail(outcomeId, routeIndex)).thenReturn(detail);

        // THEN
        mockMvc.perform(get("/wbs/special-cases/{outcomeId}/new", outcomeId)
                        .param("routeIndex", String.valueOf(routeIndex)))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/new-special-case"))
                .andExpect(model().attributeExists("specialCase"))
                .andExpect(model().attribute("categoryName", "ABO Grouping"))
                .andExpect(model().attribute("outcomeId", outcomeId))
                .andExpect(model().attribute("routeQuestions", route.getQuestions()))
                .andExpect(model().attribute("routeExpectedAnswers", route.getExpectedAnswers()))
                .andExpect(model().attribute("routeIndex", routeIndex));

        verify(wbsNewEditSpecialCaseService).getSpecialCaseDetail(outcomeId, routeIndex);
        verifyNoInteractions(wbsSpecialCaseDetailsService);
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void editSpecialCase_populatesModelAndReturnsEditView() throws Exception {

        // GIVEN
        Long specialCaseId = 5L;
        Long outcomeId = 30L;

        Outcome outcome = new Outcome();
        outcome.setId(outcomeId);

        SpecialCase specialCase = new SpecialCase();
        specialCase.setId(specialCaseId);
        specialCase.setOutcome(outcome);

        // WHEN
        when(wbsNewEditSpecialCaseService.findByIdValidated(specialCaseId)).thenReturn(specialCase);

        WBSQuestionRouteViewDTO route = new WBSQuestionRouteViewDTO();
        route.setSpecialCaseId(specialCaseId);
        route.setQuestions(Arrays.asList("Q1", "Q2"));

        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setCategoryName("Rh");
        detail.setRoutes(Collections.singletonList(route));

        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(outcomeId)).thenReturn(detail);

        // THEN
        mockMvc.perform(get("/wbs/special-cases/{id}/edit", specialCaseId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/edit-special-case"))
                .andExpect(model().attribute("specialCase", specialCase))
                .andExpect(model().attribute("categoryName", "Rh"))
                .andExpect(model().attribute("outcomeId", outcomeId))
                .andExpect(model().attribute("routeQuestions", route.getQuestions()));

        verify(wbsNewEditSpecialCaseService).findByIdValidated(specialCaseId);
        verify(wbsSpecialCaseDetailsService).getSpecialCaseDetail(outcomeId);
    }
}
