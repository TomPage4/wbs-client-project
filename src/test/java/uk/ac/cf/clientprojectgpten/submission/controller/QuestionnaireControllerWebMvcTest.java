//package uk.ac.cf.clientprojectgpten.submission.controller;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//import uk.ac.cf.clientprojectgpten.category.model.Category;
//import uk.ac.cf.clientprojectgpten.hospital.model.Hospital;
//import uk.ac.cf.clientprojectgpten.question.model.Question;
//import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
//import uk.ac.cf.clientprojectgpten.submission.service.QuestionnaireService;
//import uk.ac.cf.clientprojectgpten.user.model.UserAccount;
//
//import java.util.ArrayList;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.BDDMockito.given;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(controllers = QuestionnaireController.class)
//@AutoConfigureMockMvc(addFilters = false) // ignore security filters in this slice test
//class QuestionnaireControllerWebMvcTest {
//
//    @Autowired
//    MockMvc mockMvc;
//
//    @MockitoBean
//    QuestionnaireService questionnaireService;
//
//
//    @Test
//    void startQuestionnaire_rendersQuestionView() throws Exception {
//        Category category = new Category();
//        category.setId(1L);
//        category.setName("ABO Grouping");
//
//        QuestionnaireSubmission submission = new QuestionnaireSubmission();
//        submission.setId(42L);
//        submission.setCategory(category);
//        submission.setAnswers(new ArrayList<>());
//
//        Question question = new Question();
//        question.setId(100L);
//        question.setCategory(category);
//        question.setText("Do you have a valid ABO?");
//
//        given(questionnaireService.startNewSubmission(eq(1L), any(UserAccount.class), any(Hospital.class)))
//                .willReturn(submission);
//        given(questionnaireService.getStartQuestion(category)).willReturn(question);
//
//        mockMvc.perform(get("/questionnaire/start/1"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("questionnaire/question"))
//                .andExpect(model().attributeExists("submission"))
//                .andExpect(model().attributeExists("question"))
//                .andExpect(model().attributeExists("form"));
//    }
//
//    @Test
//    void missingAnswer_staysOnSamePageWithError() throws Exception {
//        Category category = new Category();
//        category.setId(1L);
//
//        QuestionnaireSubmission submission = new QuestionnaireSubmission();
//        submission.setId(42L);
//        submission.setCategory(category);
//
//        Question question = new Question();
//        question.setId(100L);
//        question.setCategory(category);
//        question.setText("Do you have a valid ABO?");
//
//        given(questionnaireService.getSubmission(42L)).willReturn(submission);
//        given(questionnaireService.getQuestion(100L)).willReturn(question);
//
//        mockMvc.perform(post("/questionnaire/42/question/100"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("questionnaire/question"))
//                .andExpect(model().attributeHasFieldErrors("form", "answer"));
//    }
//
//    @Test
//    void validAnswer_showsCompletedViewWhenNoNextQuestion() throws Exception {
//        Category category = new Category();
//        category.setId(1L);
//
//        QuestionnaireSubmission submission = new QuestionnaireSubmission();
//        submission.setId(42L);
//        submission.setCategory(category);
//
//        Question question = new Question();
//        question.setId(100L);
//        question.setCategory(category);
//        question.setText("Do you have a valid ABO?");
//
//        given(questionnaireService.getSubmission(42L)).willReturn(submission);
//        given(questionnaireService.getQuestion(100L)).willReturn(question);
//        given(questionnaireService.recordAnswerAndGetNext(submission, question, true))
//                .willReturn(null); // means questionnaire has finished
//
//        mockMvc.perform(post("/questionnaire/42/question/100")
//                        .param("answer", "true"))
//                .andExpect(status().isFound())
//                .andExpect(view().name("redirect:/submissions/{submissionId}/complete"))
//                .andExpect(redirectedUrl("/submissions/42/complete"));
//    }
//}
