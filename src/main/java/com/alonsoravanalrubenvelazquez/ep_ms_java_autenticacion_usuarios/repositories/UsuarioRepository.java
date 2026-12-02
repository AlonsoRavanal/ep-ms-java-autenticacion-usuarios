package com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alonsoravanalrubenvelazquez.ep_ms_java_autenticacion_usuarios.entities.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

}
