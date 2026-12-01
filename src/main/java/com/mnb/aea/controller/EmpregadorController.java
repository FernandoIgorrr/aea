package com.mnb.aea.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.dto.EmpregadorCadastroDTO;
import com.mnb.aea.domain.model.Empregador;
import com.mnb.aea.service.EmpregadorService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/empregadores")
public class EmpregadorController {

    private final EmpregadorService empregadorService;

    public EmpregadorController(EmpregadorService empregadorService) {
        this.empregadorService = empregadorService;
    }

    @GetMapping
    public List<Empregador> findAll() {
        return empregadorService.findAll();
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<Empregador> cadastrar(@Valid @RequestBody EmpregadorCadastroDTO dto) {
        // TODO: process POST request
        Empregador empregadorCriado = empregadorService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(empregadorCriado);
    }

    @PutMapping("/atualizar")
    public ResponseEntity<Empregador> atualizar(@RequestBody Empregador empregador) {

        var atualizado = empregadorService.atualizar(empregador);
        return ResponseEntity.ok(atualizado);
    }

}
