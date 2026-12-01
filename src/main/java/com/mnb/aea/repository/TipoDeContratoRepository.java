package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.TipoDeContrato;

public interface TipoDeContratoRepository extends JpaRepository<TipoDeContrato, Short> {
    
}
