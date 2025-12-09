package uk.ac.cf.clientprojectgpten.specialcase.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.specialcase.dto.WBSSpecialCaseDetailDTO;
import uk.ac.cf.clientprojectgpten.specialcase.service.WBSSpecialCaseDetailsService;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSSpecialCaseDetailController.class)
class WBSSpecialCaseDetailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSSpecialCaseDetailsService wbsSpecialCaseDetailsService;

    @Test
    @WithMockUser
    void showSpecialCaseDetail_populatesModelAndReturnsDetailView() throws Exception {

//        GIVEN
        Long outcomeId = 60L;
        WBSSpecialCaseDetailDTO detail = new WBSSpecialCaseDetailDTO();
        detail.setCategoryName("ABO Grouping");

//        WHEN
        when(wbsSpecialCaseDetailsService.getSpecialCaseDetail(eq(outcomeId))).thenReturn(detail);

//        THEN
        mockMvc.perform(get("/wbs/special-cases/{outcomeId}", outcomeId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/special-case-details"))
                .andExpect(model().attribute("detail", detail));

        verify(wbsSpecialCaseDetailsService).getSpecialCaseDetail(outcomeId);
    }
}
