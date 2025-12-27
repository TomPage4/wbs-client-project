package uk.ac.cf.clientprojectgpten.submission.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.security.SecurityConfig;
import uk.ac.cf.clientprojectgpten.submission.dto.RecommendationResultDTO;
import uk.ac.cf.clientprojectgpten.submission.model.QuestionnaireSubmission;
import uk.ac.cf.clientprojectgpten.submission.service.AdminSubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminSubmissionController.class)
@Import(SecurityConfig.class)
class AdminSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmissionViewService submissionViewService;

    @MockitoBean
    private AdminSubmissionService adminSubmissionService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void completeSubmissionAdminGet_populatesModelAndReturnsView() throws Exception {

//        GIVEN
        Long submissionId = 42L;
        UserAccount user = new UserAccount();
        user.setId(9L);
        user.setFirstName("David");
        user.setLastName("Jones");
        user.setEmail("david@example.com");
        RecommendationResultDTO recommendation = mock(RecommendationResultDTO.class);

        //        WHEN
        when(recommendation.isComplex()).thenReturn(false);
        when(recommendation.getExplanation()).thenReturn("Test explanation");
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(submissionId);

        doAnswer(invocation -> {
            org.springframework.ui.Model model = invocation.getArgument(1);
            model.addAttribute("recommendation", recommendation);
            model.addAttribute("answers", java.util.List.of());
            model.addAttribute("submission", submission);
            return null;
        }).when(submissionViewService).populateModelForSubmission(eq(submissionId), any(org.springframework.ui.Model.class));

        when(adminSubmissionService.findUserBySubmissionId(submissionId)).thenReturn(user);

//        THEN
        mockMvc.perform(get("/admin/submissions/{submissionId}/complete", submissionId))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/result"))
                .andExpect(model().attribute("user", user))
                .andExpect(model().attributeExists("recommendation"))
                .andExpect(model().attributeExists("answers"))
                .andExpect(model().attributeExists("submission"));

        verify(submissionViewService).populateModelForSubmission(eq(submissionId), any(org.springframework.ui.Model.class));
        verify(adminSubmissionService).findUserBySubmissionId(submissionId);
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void downloadPdf_setsAttachmentHeadersAndDelegatesToService() throws Exception {

//        GIVEN
        Long submissionId = 77L;
        UserAccount user = new UserAccount();
        user.setId(1L);
        user.setFirstName("David");
        user.setLastName("Jones");
        user.setEmail("david@example.com");

//        WHEN
        when(adminSubmissionService.findUserBySubmissionId(submissionId)).thenReturn(user);

//        THEN
        mockMvc.perform(get("/admin/submissions/{id}/download", submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\""));

        verify(adminSubmissionService).findUserBySubmissionId(submissionId);
        verify(adminSubmissionService).adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any());
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void viewPdf_setsInlineHeadersAndDelegatesToService() throws Exception {

//        GIVEN
        Long submissionId = 88L;
        UserAccount user = new UserAccount();
        user.setId(2L);
        user.setFirstName("David");
        user.setLastName("Jones");
        user.setEmail("david@example.com");

//        WHEN
        when(adminSubmissionService.findUserBySubmissionId(submissionId)).thenReturn(user);

//        THEN
        mockMvc.perform(get("/admin/submissions/{id}/pdf", submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "inline; filename=\"submission-" + submissionId + ".pdf\""));

        verify(adminSubmissionService).findUserBySubmissionId(submissionId);
        verify(adminSubmissionService).adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any());
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_USER")
    void downloadPdf_givenHospitalUser_thenReturnsNotFound() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/admin/submissions/{id}/download", 1L))
                .andExpect(status().isNotFound());

        verifyNoInteractions(submissionViewService, adminSubmissionService);
    }
}
