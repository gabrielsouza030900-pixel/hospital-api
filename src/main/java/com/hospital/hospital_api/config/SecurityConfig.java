package com.hospital.hospital_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/bootstrap").permitAll()
                .requestMatchers("/api/auditoria/**").hasRole("ADMIN")
                .requestMatchers("/api/prontuarios/**").hasAnyRole("ADMIN", "MEDICO")
                .requestMatchers("/api/enderecos/**").hasAnyRole("ADMIN", "MEDICO")
                .requestMatchers("/api/atendimentos/**").hasAnyRole("ADMIN", "MEDICO")
                .requestMatchers("/api/agendamentos/**")
                    .hasAnyRole("ADMIN", "MEDICO", "ATENDENTE")
                .requestMatchers("/api/medicos/**").hasAnyRole("ADMIN", "MEDICO")
                .requestMatchers(HttpMethod.DELETE, "/api/pacientes/**").hasRole("ADMIN")
                .requestMatchers("/api/pacientes/**").hasAnyRole("ADMIN", "MEDICO", "ATENDENTE")
                .requestMatchers(HttpMethod.POST, "/api/convenios", "/api/convenios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/convenios", "/api/convenios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/convenios", "/api/convenios/**").hasRole("ADMIN")
                .requestMatchers("/api/funcionarios/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll()
            )
            .oauth2ResourceServer(resourceServer -> resourceServer
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}