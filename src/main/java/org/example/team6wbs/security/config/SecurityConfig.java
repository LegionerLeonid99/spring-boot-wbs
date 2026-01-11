package org.example.team6wbs.security.config;


import org.example.team6wbs.security.handler.CustomAuthenticationSuccessHandler;
import org.example.team6wbs.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomUserDetailsService userDetailsService;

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
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http

                .exceptionHandling((exceptions) -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendRedirect("/login");
                        })
                )
                // Enable CSRF protection with tokens stored in server session
                .csrf((csrf) -> csrf
                        // Store CSRF token in server session (hidden from client/cookies)
                        .csrfTokenRepository(new HttpSessionCsrfTokenRepository())
                )
                
                // Enforce HTTPS for all requests
                .requiresChannel((channels) -> channels
                        .anyRequest().requiresSecure()
                )

                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers("/", "/homepage", "/login", "/register").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/*.jpg", "/*.png", "/webjars/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/senior/**").hasRole("SENIOR_STAFF")
                        .requestMatchers("/h2-console/**").hasRole("ADMIN") // Restrict H2 console access to ADMIN role
                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login")
                        .successHandler(successHandler)
                        .permitAll()
                )
                //Disable CSRF for H2 console
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                )
                //Allow frames from the same origin for H2 console
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )

                .rememberMe((remember) -> remember
                        .key("wbs-secure-unique-key")
                        .tokenValiditySeconds(7 * 24 * 60 * 60)
                        .userDetailsService(userDetailsService)
                )


                .logout((logout) -> logout
                        .logoutSuccessUrl("/homepage")
                        .deleteCookies("JSESSIONID", "remember-me")
                        .permitAll()
                );

        return http.build();
    }
}
