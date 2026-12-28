package tn.fst.spring.livraisoncolis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
