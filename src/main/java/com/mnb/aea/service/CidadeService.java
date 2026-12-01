package com.mnb.aea.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mnb.aea.domain.model.Cidade;
import com.mnb.aea.repository.CidadeRepository;

@Service
public class CidadeService {
    
    private final CidadeRepository cidadeRepository;

    public CidadeService(CidadeRepository cidadeRepository) {
        this.cidadeRepository = cidadeRepository;
    }

    public List<Cidade> findAll() {
        return cidadeRepository.findAll();
    }
}
