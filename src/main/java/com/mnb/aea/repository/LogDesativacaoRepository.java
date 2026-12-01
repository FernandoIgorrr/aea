package com.mnb.aea.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.LogAminAction;

public interface LogDesativacaoRepository extends JpaRepository<LogAminAction, Integer> {
    
}
