package uk.ac.cf.clientprojectgpten.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import uk.ac.cf.clientprojectgpten.user.security.RoleBasedAuthenticationSuccessHandler;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        // BCrypt – secure one-way hashing
//        return new BCryptPasswordEncoder();
//    }

    // use this for development
    @Bean
    public PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(true); // generic error
        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new RoleBasedAuthenticationSuccessHandler();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())
                .csrf(csrf -> csrf

                        .ignoringRequestMatchers("/h2-console/**")
                )
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/images/**",
                                "/error",
                                "/error/**"
                        ).permitAll()
                        // WBS admin pages – ONLY WBS_ADMIN may see these
                        .requestMatchers("/wbs/**")
                        .hasRole("WBS_ADMIN")

                        // Hospital admin pages – ONLY HOSPITAL_ADMIN may see these
                        .requestMatchers("/admin/**")
                        .hasAnyRole("HOSPITAL_ADMIN", "WBS_ADMIN")

                        // Clinical / live-mode pages – all logged-in roles allowed
                        .requestMatchers(
                                "/",
                                "/category",
                                "/questionnaire/**",
                                "/submissions/**",
                                "/resources/**"
                        ).hasAnyRole("HOSPITAL_USER", "HOSPITAL_ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")   //  POST /login goes to Spring Security
                        .successHandler(authenticationSuccessHandler())
                        .failureUrl("/login?error")     //
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            request.setAttribute("jakarta.servlet.error.status_code", 404);
                            response.setStatus(404);
                            request.getRequestDispatcher("/error").forward(request, response);
                        })
                );


        return http.build();
    }
}