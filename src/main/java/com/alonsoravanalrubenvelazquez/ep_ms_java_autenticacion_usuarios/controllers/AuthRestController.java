package com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.controllers;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto.LoginRequest;
import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto.LoginResponse;
import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.services.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;

    public AuthRestController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
            authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(
            @AuthenticationPrincipal Jwt jwt) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put(
            "email",
            jwt.getSubject()
        );

        respuesta.put(
            "usuarioId",
            jwt.getClaim("usuarioId")
        );

        respuesta.put(
            "roles",
            jwt.getClaim("roles")
        );

        respuesta.put(
            "emitido",
            jwt.getIssuedAt()
        );

        respuesta.put(
            "expira",
            jwt.getExpiresAt()
        );

        return ResponseEntity.ok(respuesta);
    }
}