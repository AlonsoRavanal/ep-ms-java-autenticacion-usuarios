package com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto;

public record LoginRequest(
        String email,
        String contrasena
) {
}