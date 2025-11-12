package com.example.onlinequiz.config;

import com.example.onlinequiz.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                    HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                // Check authorities and redirect accordingly
                if (authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                    return;
                }

                if (authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_PARTICIPANT"))) {
                    response.sendRedirect(request.getContextPath() + "/quizzes"); // or
                                                                                  // participant
                                                                                  // dashboard
                    return;
                }

                // default fallback
                response.sendRedirect(request.getContextPath() + "/");
            }
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/participant/**", "/quizzes/**", "/attempts/**")
                        .hasAnyAuthority("ROLE_PARTICIPANT", "ROLE_ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(roleBasedSuccessHandler()) // <- use role-based handler
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll())
                .userDetailsService(userDetailsService)
                .csrf(csrf -> csrf.disable()); // disable for simplicity; enable in production

        return http.build();
    }
}

// package com.example.onlinequiz.config;

// import com.example.onlinequiz.service.CustomUserDetailsService;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import
// org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// public class SecurityConfig {

// private final CustomUserDetailsService userDetailsService;

// public SecurityConfig(CustomUserDetailsService userDetailsService) {
// this.userDetailsService = userDetailsService;
// }

// @Bean
// public PasswordEncoder passwordEncoder() {
// return new BCryptPasswordEncoder();
// }

// @Bean
// public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
// http
// .authorizeHttpRequests(auth -> auth
// .requestMatchers("/", "/login", "/register", "/css/**", "/js/**",
// "/images/**").permitAll()
// .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
// .requestMatchers("/participant/**", "/quizzes/**", "/attempts/**")
// .hasAnyAuthority("ROLE_PARTICIPANT", "ROLE_ADMIN")
// .anyRequest().authenticated())
// .formLogin(form -> form
// .loginPage("/login")
// .defaultSuccessUrl("/", true)
// .permitAll())
// .logout(logout -> logout
// .logoutUrl("/logout")
// .logoutSuccessUrl("/")
// .permitAll())
// .userDetailsService(userDetailsService)
// .csrf(csrf -> csrf.disable()); // disable for simplicity; enable in
// production

// return http.build();
// }
// }
