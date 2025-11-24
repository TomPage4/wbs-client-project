package uk.ac.cf.clientprojectgpten.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // For this user story, keep it simple. We can tighten later in a security branch.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Allow questionnaire and CSS without login
                        .requestMatchers("/questionnaire/**", "/questionnaire.css").permitAll()
                        // Allow everything else too (no auth yet)
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form.disable())   // no login form
                .httpBasic(basic -> basic.disable()); // no HTTP Basic

        return http.build();
    }
}
