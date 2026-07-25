package com.condominio.app.repository;

import com.condominio.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByTokenConvite(String tokenConvite);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
