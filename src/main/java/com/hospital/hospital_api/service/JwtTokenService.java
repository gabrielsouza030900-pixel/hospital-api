package com.hospital.hospital_api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import com.hospital.hospital_api.model.Funcionario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final Duration tokenLifetime;

    public JwtTokenService(
            JwtEncoder jwtEncoder,
            @Value("${app.security.jwt-ttl-minutes:15}") long tokenLifetimeMinutes) {
        if (tokenLifetimeMinutes <= 0) {
            throw new IllegalArgumentException("JWT_TTL_MINUTES deve ser maior que zero");
        }
        this.jwtEncoder = jwtEncoder;
        this.tokenLifetime = Duration.ofMinutes(tokenLifetimeMinutes);
    }

    public IssuedToken issue(Funcionario funcionario) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(tokenLifetime);
        String perfil = funcionario.getPerfilAcesso();
        String role = perfil == null ? "FUNCIONARIO" : switch (perfil.toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> "ADMIN";
            case "MEDICO" -> "MEDICO";
            case "ATENDENTE" -> "ATENDENTE";
            default -> "FUNCIONARIO";
        };
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("hospital-api")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(funcionario.getMatricula())
                .claim("employeeId", funcionario.getIdFuncionario())
                .claim("roles", List.of(role))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, tokenLifetime.toSeconds());
    }

    public record IssuedToken(String value, long expiresInSeconds) {
    }
}
