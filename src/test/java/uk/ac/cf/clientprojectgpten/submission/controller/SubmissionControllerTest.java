package uk.ac.cf.clientprojectgpten.submission.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionService;
import uk.ac.cf.clientprojectgpten.submission.service.SubmissionViewService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubmissionController.class)
class SubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmissionService submissionService;

    @MockitoBean
    private SubmissionViewService submissionViewService;

    @Test
    @WithMockUser
    void downloadPdf_setsHeadersAndDelegatesToSubmissionService() throws Exception {

//       GIVEN
        Long submissionId = 8L;

//        WHEN
        doNothing().when(submissionService).createSubmissionDownloadFile(eq(submissionId), any(HttpServletResponse.class));

        mockMvc.perform(get("/submissions/{id}/download", submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"submission-" + submissionId + ".pdf\""));

//        THEN
        verify(submissionService).createSubmissionDownloadFile(eq(submissionId), any(HttpServletResponse.class));
    }
}
