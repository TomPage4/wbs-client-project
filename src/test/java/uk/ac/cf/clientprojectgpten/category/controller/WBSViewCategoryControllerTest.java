package uk.ac.cf.clientprojectgpten.category.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.category.model.Category;
import uk.ac.cf.clientprojectgpten.category.repository.CategoryRepository;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSViewCategoryController.class)
class WBSViewCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @Test
    @WithMockUser
    void showCategories_handlesEmptyList() throws Exception {

//        GIVEN
        List<Category> categories = Collections.emptyList();

//        WHEN
        when(categoryRepository.findAll()).thenReturn(categories);

//        THEN
        mockMvc.perform(get("/wbs/categories"))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-categories"))
                .andExpect(model().attribute("categories", categories));

        verify(categoryRepository).findAll();
    }
}