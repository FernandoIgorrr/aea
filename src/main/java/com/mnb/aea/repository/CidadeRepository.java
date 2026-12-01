package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.Cidade;

public interface CidadeRepository extends JpaRepository<Cidade, Short> {
    
}
