package uk.ac.cf.clientprojectgpten.submission.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.submission.service.AdminSubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;

import jakarta.servlet.http.HttpServletResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminSubmissionControllerSpringBootTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminSubmissionService adminSubmissionService;

    @MockitoBean
    private SubmissionViewService submissionViewService;

    @Test
    @WithMockUser(roles = "HOSPITAL_ADMIN")
    void downloadPdf_givenHospitalAdmin_thenReturnsPdfHeadersAndBody() throws Exception {

//        GIVEN
        Long submissionId = 123L;
        UserAccount user = new UserAccount();
        user.setId(10L);
        user.setFirstName("Alice");
        user.setLastName("Jones");
        user.setEmail("alice@example.com");

//        WHEN
        when(adminSubmissionService.findUserBySubmissionId(submissionId)).thenReturn(user);

        doAnswer(invocation -> {
            HttpServletResponse response = invocation.getArgument(2);
            response.getOutputStream().write("%PDF-1.4\n%mock\n".getBytes());
            response.getOutputStream().flush();
            return null;
        }).when(adminSubmissionService).adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any(HttpServletResponse.class));

//        THEN
        mockMvc.perform(get("/admin/submissions/{id}/download", submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\""))
                .andExpect(result -> assertThat(result.getResponse().getContentAsByteArray()).isNotEmpty());

        verify(adminSubmissionService).findUserBySubmissionId(submissionId);
        verify(adminSubmissionService).adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any(HttpServletResponse.class));
        verifyNoInteractions(submissionViewService);
    }

    @Test
    @WithMockUser(roles = "HOSPITAL_USER")
    void downloadPdf_givenHospitalUser_thenReturnsNotFound() throws Exception {

//        GIVEN / WHEN / THEN
        mockMvc.perform(get("/admin/submissions/{id}/download", 1L))
                .andExpect(status().isNotFound());

        verifyNoInteractions(adminSubmissionService, submissionViewService);
    }
}
