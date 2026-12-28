package com.coursehub.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.coursehub.dto.ApiError;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService accounts(PasswordEncoder encoder,
                               @Value("${app.security.admin-password}") String admin,
                               @Value("${app.security.registrar-password}") String registrar) {
        validatePassword(admin);
        validatePassword(registrar);
        if (admin.equals(registrar)) throw new IllegalStateException("Choose different administrator and registrar passwords.");
        return new InMemoryUserDetailsManager(
            User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build(),
            User.withUsername("registrar").password(encoder.encode(registrar)).roles("REGISTRAR").build()
        );
    }

    private void validatePassword(String password) {
        if (password.isBlank() || password.codePointCount(0,password.length()) < 12 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalStateException("Set APP_ADMIN_PASSWORD and APP_REGISTRAR_PASSWORD to different passwords (12+ characters, at most 72 UTF-8 bytes).");
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, ObjectMapper mapper) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/login","/error","/favicon.ico").permitAll()
                    .requestMatchers(HttpMethod.GET,"/api/health").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "REGISTRAR")
                    .requestMatchers("/api/students/**", "/api/instructors/**", "/api/courses/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PATCH,"/api/enrollments/**").hasRole("ADMIN")
                    .requestMatchers("/api/**").hasAnyRole("ADMIN","REGISTRAR")
                    .anyRequest().authenticated())
            .formLogin(form -> form.defaultSuccessUrl("/",true).permitAll())
            // Explicit HTTP Basic is for local API testing (Postman); CSRF remains enabled.
            .httpBasic(basic -> basic.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .exceptionHandling(errors -> errors
                .defaultAuthenticationEntryPointFor((request,response,exception) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.setHeader("Cache-Control","no-store");
                    mapper.writeValue(response.getOutputStream(),new ApiError(Instant.now(),401,"Unauthorized","Sign in to continue.",request.getRequestURI(),Map.of()));
                },new AntPathRequestMatcher("/api/**"))
                .accessDeniedHandler((request,response,exception) -> {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.setHeader("Cache-Control","no-store");
                    mapper.writeValue(response.getOutputStream(),new ApiError(Instant.now(),403,"Forbidden","Permission denied or CSRF token missing/invalid.",request.getRequestURI(),Map.of()));
                }));
        return http.build();
    }
}
