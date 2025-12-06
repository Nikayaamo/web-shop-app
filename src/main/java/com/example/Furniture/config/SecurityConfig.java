package com.example.Furniture.config;

import com.example.Furniture.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// removed unused import
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;


    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(authz -> authz
                // Public pages
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**", "/h2-console/**", "/error", "/error/**", "/cart/**", "/search").permitAll()
                .requestMatchers("/furniture").permitAll() // Allow viewing furniture list
                .requestMatchers("/categories").permitAll() // Allow viewing categories
                .requestMatchers("/furniture/*/reviews").permitAll() // Allow viewing reviews
                
                // Admin only pages (more specific patterns must come BEFORE general ones)
                .requestMatchers("/furniture/new").hasRole("ADMIN")
                .requestMatchers("/furniture/*/edit").hasRole("ADMIN")
                .requestMatchers("/furniture/*/delete").hasRole("ADMIN")
                .requestMatchers("/categories/new").hasRole("ADMIN")
                .requestMatchers("/categories/*/delete").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/admin/api/**").hasRole("ADMIN")
                
                // Public furniture item viewing (must come after admin routes)
                // Use regex to match only numeric IDs, excluding "new", "edit", "delete"
                .requestMatchers(RegexRequestMatcher.regexMatcher("/furniture/\\d+")).permitAll() // Allow viewing individual items (matches /furniture/{numericId})
                
                // All other requests need authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/error/403")
                .authenticationEntryPoint((request, response, authException) -> 
                    response.sendRedirect("/login")
                )
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            .headers(headers -> headers
                .xssProtection().and()
                .frameOptions().sameOrigin() // For H2 console
            );

        return http.build();
    }
}