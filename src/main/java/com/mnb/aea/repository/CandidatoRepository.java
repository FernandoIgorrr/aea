package com.mnb.aea.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mnb.aea.domain.model.Candidato;


public interface CandidatoRepository extends JpaRepository<Candidato, Integer>{

    Optional<Candidato> findById(Integer id);

    public boolean existsByCpf(String cpf);

    Optional<Candidato> findByUsuarioEmail(String email);
    
    Optional<Candidato> findByUsuarioId(UUID id);
    

}
