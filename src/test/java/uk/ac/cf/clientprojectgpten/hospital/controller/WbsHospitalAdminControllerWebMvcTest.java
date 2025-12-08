package uk.ac.cf.clientprojectgpten.hospital.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
import uk.ac.cf.clientprojectgpten.hospital.service.HospitalAdminService;
import uk.ac.cf.clientprojectgpten.hospital.web.EditHospitalForm;
import uk.ac.cf.clientprojectgpten.hospital.web.NewHospitalForm;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// testing my WBS hospital admin MVC endpoints (no security filters)
@WebMvcTest(controllers = WbsHospitalAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
class WbsHospitalAdminControllerWebMvcTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    HospitalAdminService hospitalAdminService;

    // small helper to build a Hospital
    private Hospital makeHospital(Long id, String name, String address) {
        Hospital h = new Hospital();
        h.setId(id);
        h.setName(name);
        h.setAddress(address);
        h.setCreatedAt(LocalDateTime.now().minusDays(2));
        h.setUpdatedAt(LocalDateTime.now());
        return h;
    }

    @Test
        // testing /wbs/hospitals shows the list view and hospitals model
    void listHospitals_rendersListViewWithHospitals() throws Exception {
        Hospital h1 = makeHospital(1L, "Hospital 1", "Cardiff");
        Hospital h2 = makeHospital(2L, "Hospital 2", "Newport");

        given(hospitalAdminService.findAllHospitals())
                .willReturn(List.of(h1, h2));

        mockMvc.perform(get("/wbs/hospitals"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/hospitals/list"))
                .andExpect(model().attributeExists("hospitals"))
                .andExpect(model().attribute("hospitals", hasSize(2)))
                .andExpect(model().attribute("hospitals", hasItem(
                        hasProperty("name", is("Hospital 1"))
                )));
    }

    @Test
        // testing GET /wbs/hospitals/new shows empty NewHospitalForm
    void newHospitalForm_rendersNewViewWithEmptyForm() throws Exception {
        mockMvc.perform(get("/wbs/hospitals/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/hospitals/new"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attribute("form", instanceOf(NewHospitalForm.class)));
    }

    @Test
        // testing POST new hospital with mismatched passwords shows field error
    void createHospital_withMismatchedPasswords_showsError() throws Exception {
        mockMvc.perform(post("/wbs/hospitals/new")
                        .param("name", "New Hospital")
                        .param("address", "123 Street")
                        .param("adminFirstName", "Alex")
                        .param("adminLastName", "Smith")
                        .param("adminEmail", "alex@example.com")
                        .param("adminPassword", "password1")
                        .param("adminPasswordConfirm", "password2")
                )
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/hospitals/new"))
                .andExpect(model().attributeHasFieldErrors(
                        "form", "adminPasswordConfirm"));
    }

    @Test
        // testing POST new hospital with valid form redirects and calls service
    void createHospital_validForm_redirectsToListAndCallsService() throws Exception {
        mockMvc.perform(post("/wbs/hospitals/new")
                        .param("name", "New Hospital")
                        .param("address", "123 Street")
                        .param("adminFirstName", "Alex")
                        .param("adminLastName", "Smith")
                        .param("adminEmail", "alex@example.com")
                        .param("adminPassword", "password1")
                        .param("adminPasswordConfirm", "password1")
                )
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/wbs/hospitals"));

        verify(hospitalAdminService).createHospitalWithAdmin(any(NewHospitalForm.class));
    }

    @Test
        // testing GET edit form pre-fills hospital + admin data
    void editHospitalForm_rendersEditViewWithExistingData() throws Exception {
        Hospital hospital = makeHospital(2L, "Hospital 2", "789 Newport Road");

        UserAccount admin = new UserAccount();
        admin.setFirstName("Paul");
        admin.setLastName("Porth");
        admin.setEmail("paul@gmail.com");

        given(hospitalAdminService.getHospital(2L)).willReturn(hospital);
        given(hospitalAdminService.getPrimaryAdmin(hospital)).willReturn(admin);

        mockMvc.perform(get("/wbs/hospitals/2/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/hospitals/edit"))
                .andExpect(model().attributeExists("hospitalId"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attribute("hospitalId", 2L))
                .andExpect(model().attribute("form", instanceOf(EditHospitalForm.class)))
                .andExpect(model().attribute("form", hasProperty("name", is("Hospital 2"))));
    }

    @Test
        // testing POST edit with mismatched passwords shows error
    void updateHospital_withPasswordMismatch_showsError() throws Exception {
        mockMvc.perform(post("/wbs/hospitals/2/edit")
                        .param("name", "Hospital 2")
                        .param("address", "789 Newport Road")
                        .param("adminFirstName", "Paul")
                        .param("adminLastName", "Porth")
                        .param("adminEmail", "paul@gmail.com")
                        .param("adminPassword", "newpass")
                        .param("adminPasswordConfirm", "different")
                )
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/hospitals/edit"))
                .andExpect(model().attributeHasFieldErrors(
                        "form", "adminPasswordConfirm"));
    }

    @Test
        // testing POST edit with valid form redirects and calls update service
    void updateHospital_validForm_redirectsToListAndCallsService() throws Exception {
        mockMvc.perform(post("/wbs/hospitals/2/edit")
                        .param("name", "Hospital 2")
                        .param("address", "789 Newport Road")
                        .param("adminFirstName", "Paul")
                        .param("adminLastName", "Porth")
                        .param("adminEmail", "paul@gmail.com")
                        // leave passwords blank = keep existing password
                        .param("adminPassword", "")
                        .param("adminPasswordConfirm", "")
                )
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/wbs/hospitals"));

        verify(hospitalAdminService)
                .updateHospitalAndAdmin(eq(2L), any(EditHospitalForm.class));
    }
}
