package com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.services;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.entities.Usuario;
import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.repositories.UsuarioRepository;
import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto.LoginRequest;
import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto.LoginResponse;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    private final String issuer;
    private final long expirationMinutes;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${security.jwt.issuer}") String issuer,
            @Value("${security.jwt.expiration-minutes}") long expirationMinutes) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.expirationMinutes = expirationMinutes;
    }

    public LoginResponse login(LoginRequest request) {

        if (request.email() == null ||
            request.email().isBlank() ||
            request.contrasena() == null ||
            request.contrasena().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Email y contraseña son obligatorios"
            );
        }

        Usuario usuario = usuarioRepository
            .findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
                )
            );

        if (!passwordEncoder.matches(
                request.contrasena(),
                usuario.getContrasena())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "El usuario se encuentra inactivo"
            );
        }

        Instant ahora = Instant.now();

        Instant expiracion = ahora.plus(
            expirationMinutes,
            ChronoUnit.MINUTES
        );

        String rol = "ROLE_" + usuario.getRol().name();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .issuedAt(ahora)
            .expiresAt(expiracion)
            .subject(usuario.getEmail())
            .claim("usuarioId", usuario.getId())
            .claim("roles", List.of(rol))
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .type("JWT")
            .build();

        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(
                header,
                claims
            )
        ).getTokenValue();

        return new LoginResponse(
            token,
            "Bearer",
            Duration.between(ahora, expiracion).toSeconds(),
            usuario.getId(),
            usuario.getEmail(),
            usuario.getRol().name()
        );
    }
}