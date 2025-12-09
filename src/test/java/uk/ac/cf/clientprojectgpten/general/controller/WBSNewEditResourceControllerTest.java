package uk.ac.cf.clientprojectgpten.general.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.WBSNewEditResourceService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSNewEditResourceController.class)
class WBSNewEditResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSNewEditResourceService wbsNewEditResourceService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void editResource_validIdPopulatesModelAndReturnsEditView() throws Exception {

//        GIVEN
        Long resourceId = 5L;
        Resource form = new Resource();
        form.setId(resourceId);
        form.setTitle("Title");
        form.setUrl("https://example.com");

//        WHEN
        when(wbsNewEditResourceService.buildEditForm(resourceId)).thenReturn(form);

//        THEN
        mockMvc.perform(get("/wbs/resources/{resourceId}/edit", resourceId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/edit-resource"))
                .andExpect(model().attribute("resourceForm", form));
        verify(wbsNewEditResourceService).buildEditForm(resourceId);
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void newResource_addsEmptyFormAndReturnsNewResourceView() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/wbs/resources/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/new-resource"))
                .andExpect(model().attributeExists("resourceForm"));
    }
}
