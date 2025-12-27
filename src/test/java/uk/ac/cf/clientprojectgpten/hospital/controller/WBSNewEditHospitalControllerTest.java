package uk.ac.cf.clientprojectgpten.hospital.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.hospital.dto.WBSManageHospitalDTO;
import uk.ac.cf.clientprojectgpten.hospital.service.WBSNewEditHospitalService;
import uk.ac.cf.clientprojectgpten.security.SecurityConfig;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSNewEditHospitalController.class)
@Import(SecurityConfig.class)
class WBSNewEditHospitalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSNewEditHospitalService wbsNewEditHospitalService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void newHospital_populatesModelWithFormAndReturnsNewView() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/wbs/hospitals/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/new-hospital"))
                .andExpect(model().attributeExists("hospitalForm"));

        verifyNoInteractions(wbsNewEditHospitalService);
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void createHospital_validForm_callsServiceAndRedirects() throws Exception {

//        GIVEN
        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital");
        form.setHospitalAddress("Heath Park, Cardiff");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Charlie");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("");
        form.setAdminTwoLastName("");
        form.setAdminTwoEmail("");
        form.setAdminTwoConfirmEmail("");

//        WHEN
        doNothing().when(wbsNewEditHospitalService).createHospital(any(WBSManageHospitalDTO.class));

//        THEN
        mockMvc.perform(post("/wbs/hospitals")
                        .with(csrf())
                        .param("hospitalName", form.getHospitalName())
                        .param("hospitalAddress", form.getHospitalAddress())
                        .param("adminOneFirstName", form.getAdminOneFirstName())
                        .param("adminOneLastName", form.getAdminOneLastName())
                        .param("adminOneEmail", form.getAdminOneEmail())
                        .param("adminOneConfirmEmail", form.getAdminOneConfirmEmail())
                        .param("adminTwoFirstName", form.getAdminTwoFirstName())
                        .param("adminTwoLastName", form.getAdminTwoLastName())
                        .param("adminTwoEmail", form.getAdminTwoEmail())
                        .param("adminTwoConfirmEmail", form.getAdminTwoConfirmEmail()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wbs/hospitals"));

        verify(wbsNewEditHospitalService).createHospital(any(WBSManageHospitalDTO.class));
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void editHospital_populatesModelAndReturnsEditView() throws Exception {

//        GIVEN
        Long hospitalId = 7L;

        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital");
        form.setHospitalAddress("Heath Park, Cardiff");

//        WHEN
        when(wbsNewEditHospitalService.buildEditForm(hospitalId)).thenReturn(form);

//        THEN
        mockMvc.perform(get("/wbs/hospitals/{hospitalId}/edit", hospitalId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/edit-hospital"))
                .andExpect(model().attribute("hospitalForm", form))
                .andExpect(model().attribute("hospitalId", hospitalId));

        verify(wbsNewEditHospitalService).buildEditForm(hospitalId);
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void updateHospital_validForm_callsServiceAndRedirects() throws Exception {

//        GIVEN
        Long hospitalId = 7L;

        WBSManageHospitalDTO form = new WBSManageHospitalDTO();
        form.setHospitalName("Cardiff Hospital Updated");
        form.setHospitalAddress("Heath Park, Cardiff");
        form.setAdminOneFirstName("Charlie");
        form.setAdminOneLastName("Admin");
        form.setAdminOneEmail("charlie@ch.com");
        form.setAdminOneConfirmEmail("charlie@ch.com");
        form.setAdminTwoFirstName("");
        form.setAdminTwoLastName("");
        form.setAdminTwoEmail("");
        form.setAdminTwoConfirmEmail("");

//        WHEN
        doNothing().when(wbsNewEditHospitalService).updateHospital(eq(hospitalId), any(WBSManageHospitalDTO.class));

//        THEN
        mockMvc.perform(post("/wbs/hospitals/{hospitalId}", hospitalId)
                        .with(csrf())
                        .param("hospitalName", form.getHospitalName())
                        .param("hospitalAddress", form.getHospitalAddress())
                        .param("adminOneFirstName", form.getAdminOneFirstName())
                        .param("adminOneLastName", form.getAdminOneLastName())
                        .param("adminOneEmail", form.getAdminOneEmail())
                        .param("adminOneConfirmEmail", form.getAdminOneConfirmEmail())
                        .param("adminTwoFirstName", form.getAdminTwoFirstName())
                        .param("adminTwoLastName", form.getAdminTwoLastName())
                        .param("adminTwoEmail", form.getAdminTwoEmail())
                        .param("adminTwoConfirmEmail", form.getAdminTwoConfirmEmail()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wbs/hospitals"));

        verify(wbsNewEditHospitalService).updateHospital(eq(hospitalId), any(WBSManageHospitalDTO.class));
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void deleteHospital_callsServiceAndRedirects() throws Exception {

//        GIVEN
        Long hospitalId = 9L;

//        WHEN
        doNothing().when(wbsNewEditHospitalService).deleteHospital(hospitalId);

//        THEN
        mockMvc.perform(post("/wbs/hospitals/{hospitalId}/delete", hospitalId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wbs/hospitals"));

        verify(wbsNewEditHospitalService).deleteHospital(hospitalId);
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void resetAdminPassword_callsServiceAndRedirectsToEdit() throws Exception {

//        GIVEN
        Long hospitalId = 3L;
        Long adminId = 11L;

//        WHEN
        doNothing().when(wbsNewEditHospitalService).resetHospitalAdminPassword(hospitalId, adminId);

//        THEN
        mockMvc.perform(post("/wbs/hospitals/{hospitalId}/admins/{adminId}/reset-password", hospitalId, adminId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/wbs/hospitals/" + hospitalId + "/edit"));

        verify(wbsNewEditHospitalService).resetHospitalAdminPassword(hospitalId, adminId);
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void newHospital_whenNotWbsAdmin_thenNotFound() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/wbs/hospitals/new"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(wbsNewEditHospitalService);
    }
}
