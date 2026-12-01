package com.mnb.aea.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.domain.dto.EmpregadorCadastroDTO;
import com.mnb.aea.domain.model.Empregador;
import com.mnb.aea.repository.EmpregadorRepository;

import jakarta.transaction.Transactional;

@Service
public class EmpregadorService {

    private final EmpregadorRepository empregadorRepository;

    public EmpregadorService(EmpregadorRepository empregadorRepository) {
        this.empregadorRepository = empregadorRepository;
    }

    public List<Empregador> findAll() {
        return empregadorRepository.findAll();
    }

    @Transactional
    public Empregador cadastrar(EmpregadorCadastroDTO dto) {
        Empregador empregador = new Empregador();
        empregador.setNome(dto.nome());
        return empregadorRepository.save(empregador);
    }

    @Transactional
    public Empregador atualizar(Empregador e) {
        Empregador empregador = empregadorRepository.findById(e.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empregador não encontrado"));

        empregador.setNome(e.getNome());
        return empregadorRepository.save(empregador);
    }
}
