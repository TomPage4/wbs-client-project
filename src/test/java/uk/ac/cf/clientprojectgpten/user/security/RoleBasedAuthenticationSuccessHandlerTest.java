package uk.ac.cf.clientprojectgpten.user.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RoleBasedAuthenticationSuccessHandlerTest {

//    @Test
//    void redirectsHospitalUserToDashboard() throws Exception {
//        RoleBasedAuthenticationSuccessHandler handler = new RoleBasedAuthenticationSuccessHandler();
//
//        var auth = new UsernamePasswordAuthenticationToken(
//                "clinician@example.com",
//                "password",
//                List.of(new SimpleGrantedAuthority("ROLE_HOSPITAL_USER"))
//        );
//
//        MockHttpServletRequest request = new MockHttpServletRequest();
//        MockHttpServletResponse response = new MockHttpServletResponse();
//
//        handler.onAuthenticationSuccess(request, response, auth);
//
//
//        assertThat(response.getRedirectedUrl()).isEqualTo("/category");
//    }
}