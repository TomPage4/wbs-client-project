package uk.ac.cf.clientprojectgpten.category.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.service.WBSNewEditCategoryService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSNewEditCategoryController.class)
class WBSNewEditCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSNewEditCategoryService wbsNewEditCategoryService;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void newCategory_addsEmptyFormAndReturnsNewCategoryView() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/wbs/categories/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/new-category"))
                .andExpect(model().attributeExists("categoryForm"));
    }

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void editCategory_loadsFormFromServiceAndReturnsEditView() throws Exception {

//        GIVEN
        Long categoryId = 5L;
        Category form = new Category();
        form.setName("ABO Grouping");
        form.setDescription("Description");

//        WHEN
        when(wbsNewEditCategoryService.buildEditForm(categoryId)).thenReturn(form);

//        THEN
        mockMvc.perform(get("/wbs/categories/{categoryId}/edit", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/edit-category"))
                .andExpect(model().attribute("categoryForm", form));

        verify(wbsNewEditCategoryService).buildEditForm(categoryId);
    }
}
