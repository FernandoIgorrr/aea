package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.Empregador;

public interface EmpregadorRepository extends JpaRepository<Empregador, Short> {
    
}
