package com.tienda.tienda.repository;

import com.tienda.tienda.domain.RegistroToken;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface RegistroTokenRepository extends JpaRepository<RegistroToken, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RegistroToken r WHERE r.idUsuario = :idUsuario")
    Optional<RegistroToken> buscarParaActivar(Integer idUsuario);
}
