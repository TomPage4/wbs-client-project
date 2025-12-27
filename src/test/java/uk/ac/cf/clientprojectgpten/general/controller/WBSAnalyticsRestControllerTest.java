package uk.ac.cf.clientprojectgpten.general.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class WBSAnalyticsRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "wbs@test.com", roles = "WBS_ADMIN")
    public void testGetCategoryDistribution() throws Exception {
        mockMvc.perform(get("/wbs/api/category-distribution")
                        .param("complexity", "COMPLEX")
                        .param("period", "overall"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.['ABO Grouping']").exists());
    }

    @Test
    @WithMockUser(username = "wbs@test.com", roles = "WBS_ADMIN")
    public void testGetTopTriggers() throws Exception {
        mockMvc.perform(get("/wbs/api/top-triggers")
                        .param("period", "1y"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

//    @Test
//    @WithMockUser(username = "user@test.com", roles = "HOSPITAL_USER")
//    public void testHospitalUserCannotAccessWbsData() throws Exception {
//        mockMvc.perform(get("/wbs/api/category-distribution"))
//                .andExpect(status().isForbidden()); // should return 403
//    }
}