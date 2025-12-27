package uk.ac.cf.clientprojectgpten.hospital.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.service.WBSViewHospitalService;
import uk.ac.cf.clientprojectgpten.security.SecurityConfig;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSViewHospitalController.class)
@Import(SecurityConfig.class)
class WBSViewHospitalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSViewHospitalService wbsViewHospitalService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void wbsShowHospitals_withDefaultParams_populatesModelAndReturnsView() throws Exception {

//        GIVEN
        Hospital hospital1 = new Hospital();
        hospital1.setId(1L);
        hospital1.setName("Hospital One");

        Hospital hospital2 = new Hospital();
        hospital2.setId(2L);
        hospital2.setName("Hospital Two");

        List<Hospital> hospitals = List.of(hospital1, hospital2);

//        WHEN
        when(wbsViewHospitalService.findHospitals(null, "asc")).thenReturn(hospitals);

//        THEN
        mockMvc.perform(get("/wbs/hospitals"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-hospitals"))
                .andExpect(model().attribute("hospitals", hospitals))
                .andExpect(model().attribute("sort", (Object) null))
                .andExpect(model().attribute("direction", "asc"));

        verify(wbsViewHospitalService).findHospitals(null, "asc");
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void wbsShowHospitals_withSortAndDirection_passesParamsToService() throws Exception {

//        GIVEN
        String sort = "name";
        String direction = "desc";

        List<Hospital> hospitals = List.of();

//        WHEN
        when(wbsViewHospitalService.findHospitals(sort, direction)).thenReturn(hospitals);

//        THEN
        mockMvc.perform(get("/wbs/hospitals")
                        .param("sort", sort)
                        .param("direction", direction))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-hospitals"))
                .andExpect(model().attribute("hospitals", hospitals))
                .andExpect(model().attribute("sort", sort))
                .andExpect(model().attribute("direction", direction));

        verify(wbsViewHospitalService).findHospitals(sort, direction);
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void wbsShowHospitals_whenNotWbsAdmin_thenForbidden() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/wbs/hospitals"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(wbsViewHospitalService);
    }
}
