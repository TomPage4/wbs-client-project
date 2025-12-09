package uk.ac.cf.clientprojectgpten.question.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.question.dto.WBSNewEditQuestionDTO;
import uk.ac.cf.clientprojectgpten.question.model.Question;
import uk.ac.cf.clientprojectgpten.question.repository.WBSViewQuestionRepository;
import uk.ac.cf.clientprojectgpten.question.service.WBSNewEditQuestionService;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WBSNewEditQuestionController.class)
class WBSNewEditQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WBSNewEditQuestionService wbsNewEditQuestionService;

    @MockitoBean
    private WBSViewQuestionRepository wbsViewQuestionRepository;

    @Test
    @WithMockUser(roles = "WBS_ADMIN")
    void newQuestion_populatesModelWithCategoryQuestionsAndEmptyForm() throws Exception {

//        GIVEN
        Long categoryId = 1L;

        Question firstQuestion = new Question();
        firstQuestion.setId(10L);

        List<Question> availableQuestions = new ArrayList<>();
        availableQuestions.add(firstQuestion);

//        WHEN
        when(wbsNewEditQuestionService.getCategoryName(categoryId)).thenReturn("ABO Grouping");
        when(wbsViewQuestionRepository.findByCategoryId(categoryId)).thenReturn(availableQuestions);

//        THEN
        mockMvc.perform(get("/wbs/{categoryId}/questions/new", categoryId))
                .andExpect(status().isOk())
                .andExpect(view().name("wbs/new-question"))
                .andExpect(model().attribute("categoryId", categoryId))
                .andExpect(model().attribute("category", "ABO Grouping"))
                .andExpect(model().attributeExists("questionForm"))
                .andExpect(model().attribute("availableQuestions", availableQuestions));

        verify(wbsNewEditQuestionService).getCategoryName(categoryId);
        verify(wbsViewQuestionRepository).findByCategoryId(categoryId);
    }
}
