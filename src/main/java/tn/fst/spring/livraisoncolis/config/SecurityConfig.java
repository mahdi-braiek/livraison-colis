package tn.fst.spring.livraisoncolis.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import tn.fst.spring.livraisoncolis.exception.ErreurApi;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/colis/suivi/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/colis/non-affectes").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/colis/en-retard").hasAnyRole("ADMIN", "EXPEDITEUR")
                        .requestMatchers(HttpMethod.POST, "/api/colis").hasAnyRole("ADMIN", "EXPEDITEUR")
                        .requestMatchers(HttpMethod.PUT, "/api/colis/**").hasAnyRole("ADMIN", "EXPEDITEUR")
                        .requestMatchers(HttpMethod.DELETE, "/api/colis/**").hasAnyRole("ADMIN", "EXPEDITEUR")
                        .requestMatchers(HttpMethod.PATCH, "/api/colis/*/statut").hasAnyRole("ADMIN", "LIVREUR")
                        .requestMatchers(HttpMethod.GET, "/api/colis", "/api/colis/**")
                                .hasAnyRole("ADMIN", "EXPEDITEUR", "LIVREUR")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                ecrireErreurJson(
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "Authentification requise."
                                ))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                ecrireErreurJson(
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        "Accès refusé pour cette ressource."
                                ))
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void ecrireErreurJson(
            HttpServletResponse response,
            HttpStatus status,
            String message
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ErreurApi erreur = ErreurApi.de(status.value(), message);
        String messageEchappe = erreur.message()
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
        String body = """
                {"status":%d,"message":"%s","date":"%s"}
                """.formatted(erreur.status(), messageEchappe, erreur.date());
        response.getWriter().write(body);
    }
}
