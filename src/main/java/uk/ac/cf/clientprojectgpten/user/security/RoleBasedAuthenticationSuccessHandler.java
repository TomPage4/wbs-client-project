package uk.ac.cf.clientprojectgpten.user.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Collection;

public class RoleBasedAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Override
    // redirecting after login based on the user's role
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException  {

        String targetUrl = determineTargetUrl(authentication);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    // choosing the correct landing page for the logged-in user
    private String determineTargetUrl(Authentication authentication) {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        boolean isWbsAdmin = authorities.stream()
                .anyMatch(a -> "ROLE_WBS_ADMIN".equals(a.getAuthority()));
        boolean isHospitalAdmin = authorities.stream()
                .anyMatch(a -> "ROLE_HOSPITAL_ADMIN".equals(a.getAuthority()));
        boolean isHospitalUser = authorities.stream()
                .anyMatch(a -> "ROLE_HOSPITAL_USER".equals(a.getAuthority()));

        if (isWbsAdmin) {
            return "/wbs";
        } else if (isHospitalAdmin) {
<<<<<<< src/main/java/uk/ac/cf/clientprojectgpten/user/security/RoleBasedAuthenticationSuccessHandler.java
            return "/admin";
=======
            return "/hospitaladmin";
>>>>>>> src/main/java/uk/ac/cf/clientprojectgpten/user/security/RoleBasedAuthenticationSuccessHandler.java
        } else if (isHospitalUser) {
            return "/";
        }

        // fallback
        return "/";
    }
}
