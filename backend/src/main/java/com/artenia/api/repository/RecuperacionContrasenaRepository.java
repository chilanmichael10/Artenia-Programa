package com.artenia.api.repository;

import com.artenia.api.entity.RecuperacionContrasena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecuperacionContrasenaRepository
        extends JpaRepository<RecuperacionContrasena, Integer> {

    Optional<RecuperacionContrasena> findByTokenHash(String tokenHash);

    void deleteByUsuarioIdUsuario(Integer idUsuario);
}
