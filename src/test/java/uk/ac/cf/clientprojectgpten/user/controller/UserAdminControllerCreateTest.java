package uk.ac.cf.clientprojectgpten.user.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import uk.ac.cf.clientprojectgpten.user.service.UserAccountService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserAdminController.class)
public class UserAdminControllerCreateTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    UserAccountService service;

//    @Test
//    void createUser_redirectsOnSuccess() throws Exception {
//        mvc.perform(post("/admin/users/new")
//                        .param("firstName", "A")
//                        .param("lastName", "B")
//                        .param("email", "x@test.com")
//                        .param("password", "123")
//                        .param("confirmPassword", "123"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/admin/users"));
//    }
}
