package uk.ac.cf.clientprojectgpten.general.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.general.model.Resource;
import uk.ac.cf.clientprojectgpten.general.service.WBSViewResourceService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSViewResourceController.class)
class WBSViewResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSViewResourceService wbsViewResourceService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void wbsShowResource_withSearchParameterPopulatesModelAndReturnsView() throws Exception {

//        GIVEN
        String search = "guide";

        Resource firstResource = new Resource();
        firstResource.setTitle("First Guide");
        Resource secondResource = new Resource();
        secondResource.setTitle("Second Guide");
        List<Resource> resources = Arrays.asList(firstResource, secondResource);

//        WHEN
        when(wbsViewResourceService.wbsSearchResources(eq(search))).thenReturn(resources);

//        THEN
        mockMvc.perform(get("/wbs/resources").param("searchResources", search))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-resources"))
                .andExpect(model().attribute("resources", resources))
                .andExpect(model().attribute("searchResources", search));

        verify(wbsViewResourceService).wbsSearchResources(eq(search));
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void wbsShowResource_withoutSearchParameterUsesNullAndReturnsView() throws Exception {

//        GIVEN
        List<Resource> resources = Collections.emptyList();

//        WHEN
        when(wbsViewResourceService.wbsSearchResources(null)).thenReturn(resources);

//        THEN
        mockMvc.perform(get("/wbs/resources"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-resources"))
                .andExpect(model().attribute("resources", resources))
                .andExpect(model().attribute("searchResources", (String) null));

        verify(wbsViewResourceService).wbsSearchResources(null);
    }
}
