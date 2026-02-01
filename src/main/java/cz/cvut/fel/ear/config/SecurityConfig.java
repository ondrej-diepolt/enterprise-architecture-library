package cz.cvut.fel.ear.config;

import cz.cvut.fel.ear.security.AuthenticationFailure;
import cz.cvut.fel.ear.security.AuthenticationSuccess;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final AuthenticationSuccess authenticationSuccess;
    private final AuthenticationFailure authenticationFailure;

    public SecurityConfig(AuthenticationSuccess authenticationSuccess,
                          AuthenticationFailure authenticationFailure) {
        this.authenticationSuccess = authenticationSuccess;
        this.authenticationFailure = authenticationFailure;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Veřejné (prohlížení katalogu)
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/books/**").permitAll()
                        .requestMatchers("/authors/**").permitAll()
                        .requestMatchers("/genres/**").permitAll()
                        .requestMatchers("/comments/**").permitAll()
                        .requestMatchers("/users/**").permitAll()
                        .requestMatchers("/register").permitAll()
                        .requestMatchers("/orders/**").permitAll()

                        .requestMatchers("/login", "/logout").permitAll()

                        // Všechny ostatní endpointy vyžadují přihlášení
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginProcessingUrl("/login")
                        .successHandler(authenticationSuccess)
                        .failureHandler(authenticationFailure)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(authenticationSuccess)
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .maximumSessions(1)
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}