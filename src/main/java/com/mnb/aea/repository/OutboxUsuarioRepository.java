package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.usuario.OutboxUsuario;

public interface OutboxUsuarioRepository extends JpaRepository<OutboxUsuario, Integer> {
    
}
