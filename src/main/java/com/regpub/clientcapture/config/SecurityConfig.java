
package com.regpub.clientcapture.config;

import com.regpub.clientcapture.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          PasswordEncoder passwordEncoder) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/forgot-password", "/reset-password", "/css/**", "/js/**", "/error").permitAll()
                        .requestMatchers("/api/users").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/tasks", "/api/tasks/**").permitAll()
                        .requestMatchers("/reports/**").hasAnyRole("ADMIN", "LEAD")
                        .requestMatchers("/reports/tasks").hasAnyRole("ADMIN", "LEAD")
                        .requestMatchers("/api/reports/**").hasAnyRole("ADMIN", "LEAD")
                        .requestMatchers("/api/tasks/assign").hasAnyRole("ADMIN", "LEAD")
                        .requestMatchers("/api/tasks/start").hasRole("PROCESSOR")
                        .requestMatchers("/api/submissions/**").hasRole("PROCESSOR")
                        .requestMatchers("/tasks/entries").hasAnyRole("PROCESSOR", "LEAD", "ADMIN")
                        .requestMatchers("/tasks/**").hasAnyRole("ADMIN","LEAD","PROCESSOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(new LoginSuccessHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                )
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
}
