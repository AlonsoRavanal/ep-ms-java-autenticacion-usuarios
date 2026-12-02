package com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.security.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        Long usuarioId,
        String email,
        String rol
) {
}