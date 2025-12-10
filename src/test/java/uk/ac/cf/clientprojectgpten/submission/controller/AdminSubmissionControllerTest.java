package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.submission.service.AdminSubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;
import uk.ac.cf.clientprojectgpten.user.model.UserAccount;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminSubmissionController.class)
class AdminSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmissionViewService submissionViewService;

    @MockitoBean
    private AdminSubmissionService adminSubmissionService;

    @Test
    @WithMockUser
    void downloadPdf_setsHeadersFindsUserAndDelegatesToAdminSubmissionService() throws Exception {

//        GIVEN
        Long submissionId = 8L;
        UserAccount user = new UserAccount();
        user.setId(200L);
        user.setFirstName("Admin");
        user.setLastName("User");

//        WHEN
        when(adminSubmissionService.findUserBySubmissionId(submissionId)).thenReturn(user);
        doNothing().when(adminSubmissionService)
                .adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any(HttpServletResponse.class));

//        THEN
        mockMvc.perform(get("/admin/submissions/{id}/download", submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\""));

        verify(adminSubmissionService).findUserBySubmissionId(submissionId);
        verify(adminSubmissionService).adminCreateSubmissionDownloadFile(eq(submissionId), eq(user), any(HttpServletResponse.class));
    }
}
