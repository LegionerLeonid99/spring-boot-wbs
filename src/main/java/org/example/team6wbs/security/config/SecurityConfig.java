package org.example.team6wbs.security.config;

import org.example.team6wbs.security.handler.CustomAuthenticationSuccessHandler;
import org.example.team6wbs.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomUserDetailsService userDetailsService;

    // @Lazy breaks the circular dependency causing the autowiring crash
    public SecurityConfig(@Lazy CustomAuthenticationSuccessHandler successHandler,
                          @Lazy CustomUserDetailsService userDetailsService) {
        this.successHandler = successHandler;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Enable CSRF with Cookie repository
                .csrf((csrf) -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers("/", "/homepage", "/login", "/register").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/*.jpg", "/*.png", "/webjars/**").permitAll()

                        // Protect Admin routes
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Protect Senior Staff routes
                        // Assumes your Role enum has a value SENIOR_STAFF
                        .requestMatchers("/senior/**").hasRole("SENIOR_STAFF")

                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login")
                        .successHandler(successHandler)
                        .permitAll()
                )
                .logout((logout) -> logout
                        .logoutSuccessUrl("/homepage")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            System.out.println("=== AUTH FAILED ===");
            System.out.println("Exception: " + exception.getClass().getName());
            System.out.println("Message: " + exception.getMessage());
            response.sendRedirect("/login?error");
        };
    }
}
