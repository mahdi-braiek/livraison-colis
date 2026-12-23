package tn.fst.spring.livraisoncolis.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Comptes en mémoire réservés au profil "dev" pour tester Swagger / Postman
 * avec les données de docs/donnees-test-mysql.sql.
 * Ne jamais activer ce profil en production.
 */
@Configuration
@Profile("dev")
public class DevSecurityUsersConfig {

    @Bean
    public UserDetailsService devUserDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${dev.auth.admin.password:admin123}") String adminPassword,
            @Value("${dev.auth.expediteur.password:exp123}") String expediteurPassword,
            @Value("${dev.auth.livreur.password:liv123}") String livreurPassword
    ) {
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode(adminPassword))
                .roles("ADMIN")
                .build();

        UserDetails expediteur = User.builder()
                .username("contact@techstore.tn")
                .password(passwordEncoder.encode(expediteurPassword))
                .roles("EXPEDITEUR")
                .build();

        UserDetails livreur = User.builder()
                .username("12345678")
                .password(passwordEncoder.encode(livreurPassword))
                .roles("LIVREUR")
                .build();

        return new InMemoryUserDetailsManager(admin, expediteur, livreur);
    }
}
