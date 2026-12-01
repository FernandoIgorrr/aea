package com.mnb.aea.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mnb.aea.domain.model.TipoDeContrato;
import com.mnb.aea.repository.TipoDeContratoRepository;

@Service
public class TipoDeContratoService {
    
    private final TipoDeContratoRepository tipoDeContratoRepository;

    public TipoDeContratoService(TipoDeContratoRepository tipoDeContratoRepository) {
        this.tipoDeContratoRepository = tipoDeContratoRepository;
    }

    public List<TipoDeContrato> findAll() {
        return tipoDeContratoRepository.findAll();
    }
}
