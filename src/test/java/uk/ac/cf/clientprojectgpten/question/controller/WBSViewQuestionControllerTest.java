package uk.ac.cf.clientprojectgpten.question.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.question.dto.WBSViewQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.service.WBSViewQuestionService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSViewQuestionController.class)
class WBSViewQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSViewQuestionService wbsViewQuestionService;

    @Test
    @WithMockUser
    void showQuestions_populatesModelAndReturnsView() throws Exception {

//        GIVEN
        Long categoryId = 1L;
        WBSViewQuestionDTO firstDto = new WBSViewQuestionDTO(10L, "First question?", "05/01/2024");
        WBSViewQuestionDTO secondDto = new WBSViewQuestionDTO(20L, "Second question?", "06/01/2024");
        List<WBSViewQuestionDTO> questionDtos = Arrays.asList(firstDto, secondDto);
        String categoryName = "ABO Grouping";

//        WHEN
        when(wbsViewQuestionService.getQuestions(eq(categoryId))).thenReturn(questionDtos);
        when(wbsViewQuestionService.findCategoryNameById(eq(categoryId))).thenReturn(categoryName);

//        THEN
        mockMvc.perform(get("/wbs/{categoryId}/questions", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-questions"))
                .andExpect(model().attribute("questions", questionDtos))
                .andExpect(model().attribute("category", categoryName));

        verify(wbsViewQuestionService).getQuestions(categoryId);
        verify(wbsViewQuestionService).findCategoryNameById(categoryId);
    }

    @Test
    @WithMockUser
    void showQuestions_handlesEmptyQuestionsList() throws Exception {

//        GIVEN
        Long categoryId = 2L;
        List<WBSViewQuestionDTO> questionDtos = Collections.emptyList();
        String categoryName = "Rhesus";

//        WHEN
        when(wbsViewQuestionService.getQuestions(eq(categoryId))).thenReturn(questionDtos);
        when(wbsViewQuestionService.findCategoryNameById(eq(categoryId))).thenReturn(categoryName);

//        THEN
        mockMvc.perform(get("/wbs/{categoryId}/questions", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/view-questions"))
                .andExpect(model().attribute("questions", questionDtos))
                .andExpect(model().attribute("category", categoryName));

        verify(wbsViewQuestionService).getQuestions(categoryId);
        verify(wbsViewQuestionService).findCategoryNameById(categoryId);
    }
}
