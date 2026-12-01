package com.mnb.aea.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.dto.AdministradorCadastroDTO;
import com.mnb.aea.domain.dto.AdministradorDTO;
import com.mnb.aea.service.AdministradorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/administradores")
public class AdministradorController {

    private final AdministradorService administradorService;

    public AdministradorController(AdministradorService administradorService) {
        this.administradorService = administradorService;
    }
    
    @PostMapping("/cadastrar")
    public ResponseEntity<AdministradorDTO> cadastrar(@Valid @RequestBody AdministradorCadastroDTO dto) {
        AdministradorDTO administradorCriado = administradorService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(administradorCriado);
    }

}