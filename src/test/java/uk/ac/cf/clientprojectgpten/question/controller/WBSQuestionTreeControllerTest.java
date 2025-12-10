package uk.ac.cf.clientprojectgpten.question.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.question.dto.WBSQuestionTreeDTO;
import uk.ac.cf.clientprojectgpten.question.service.WBSQuestionTreeService;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSQuestionTreeController.class)
class WBSQuestionTreeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSQuestionTreeService wbsQuestionTreeService;

    @Test
    @WithMockUser
    void showQuestionTree_populatesModelWithCategoryMermaidStringAndReturnsView() throws Exception {

//        GIVEN
        Long categoryId = 1L;

        List<String> yesSpecialCases = new ArrayList<>();
        yesSpecialCases.add("Yes special case 1");

        List<String> noSpecialCases = new ArrayList<>();
        noSpecialCases.add("No special case 1");

        WBSQuestionTreeDTO questionDto = new WBSQuestionTreeDTO(
                10L,
                "Sample question?",
                null,
                null,
                null,
                null,
                null,
                null,
                yesSpecialCases,
                noSpecialCases
        );

        List<WBSQuestionTreeDTO> questionDtos = new ArrayList<>();
        questionDtos.add(questionDto);

        String categoryName = "ABO Grouping";
        String mermaidString = "flowchart TD\nQ10{\"Sample question?\"}\n";

//        WHEN
        when(wbsQuestionTreeService.getQuestions(eq(categoryId))).thenReturn(questionDtos);
        when(wbsQuestionTreeService.findCategoryNameById(eq(categoryId))).thenReturn(categoryName);
        when(wbsQuestionTreeService.buildMermaidString(eq(categoryId), eq(questionDtos))).thenReturn(mermaidString);

//        THEN
        mockMvc.perform(get("/wbs/{categoryId}/questions/tree", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/question-tree"))
                .andExpect(model().attribute("category", categoryName))
                .andExpect(model().attribute("mermaidString", mermaidString));

        verify(wbsQuestionTreeService).getQuestions(categoryId);
        verify(wbsQuestionTreeService).findCategoryNameById(categoryId);
        verify(wbsQuestionTreeService).buildMermaidString(categoryId, questionDtos);
    }

    @Test
    @WithMockUser
    void showQuestionTree_handlesEmptyQuestionList() throws Exception {

//        GIVEN
        Long categoryId = 2L;
        List<WBSQuestionTreeDTO> questionDtos = new ArrayList<>();
        String categoryName = "Rhesus";
        String mermaidString = "flowchart TD\n";

//        WHEN
        when(wbsQuestionTreeService.getQuestions(eq(categoryId))).thenReturn(questionDtos);
        when(wbsQuestionTreeService.findCategoryNameById(eq(categoryId))).thenReturn(categoryName);
        when(wbsQuestionTreeService.buildMermaidString(eq(categoryId), eq(questionDtos))).thenReturn(mermaidString);

//        THEN
        mockMvc.perform(get("/wbs/{categoryId}/questions/tree", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/question-tree"))
                .andExpect(model().attribute("category", categoryName))
                .andExpect(model().attribute("mermaidString", mermaidString));

        verify(wbsQuestionTreeService).getQuestions(categoryId);
        verify(wbsQuestionTreeService).findCategoryNameById(categoryId);
        verify(wbsQuestionTreeService).buildMermaidString(categoryId, questionDtos);
    }
}
