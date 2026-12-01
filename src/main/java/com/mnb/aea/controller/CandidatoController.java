package com.mnb.aea.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.dto.AlterarSenhaDTO;
import com.mnb.aea.domain.dto.CandidatoAtualizarDTO;
import com.mnb.aea.domain.dto.CandidatoAtualizarPorUsuarioIdDTO;
import com.mnb.aea.domain.dto.CandidatoCadastroDTO;
import com.mnb.aea.domain.dto.CandidatoDTO;
import com.mnb.aea.service.CandidatoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/candidatos")
public class CandidatoController {
    
    private final CandidatoService candidatoService;

    public CandidatoController(CandidatoService candidatoService) {
        this.candidatoService = candidatoService;
    }
    
    @PostMapping("/cadastrar")
    public ResponseEntity<CandidatoDTO> cadastrar(@Valid @RequestBody CandidatoCadastroDTO dto) {
        CandidatoDTO candidatoCriado = candidatoService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(candidatoCriado);
    }

    @GetMapping("/lista")
    public ResponseEntity<List<CandidatoDTO>> listar() {
        List<CandidatoDTO> candidatos = candidatoService.listar();
        return ResponseEntity.ok(candidatos);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<CandidatoDTO> buscarPorUsuarioId(@PathVariable UUID usuarioId) {
        return ResponseEntity.ok(candidatoService.buscarPorUsuarioId(usuarioId));
    }

    @GetMapping("/me")
    public ResponseEntity<CandidatoDTO> buscarMeusDados(Authentication authentication) {
        String email = authentication.getName();
        CandidatoDTO candidato = candidatoService.buscarPorEmail(email);
        return ResponseEntity.ok(candidato);
    }

    @PutMapping("/me")
    public ResponseEntity<CandidatoDTO> atualizarMeusDados(
            Authentication authentication, 
            @Valid @RequestBody CandidatoAtualizarDTO dto
    ) {
        String email = authentication.getName();
        CandidatoDTO atualizado = candidatoService.atualizarPorEmail(email, dto);
        return ResponseEntity.ok(atualizado);
    }

    @PutMapping("/atualizar-por-usuario-id")
    public ResponseEntity<CandidatoDTO> atualizarPorId(
            Authentication authentication,
            @Valid @RequestBody CandidatoAtualizarPorUsuarioIdDTO dto
    ) {
        String emailAdmin = authentication.getName();
        candidatoService.atualizarPorUsuarioId(emailAdmin, dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/me/senha")
    public ResponseEntity<Void> alterarSenha(
            Authentication authentication, 
            @Valid @RequestBody AlterarSenhaDTO dto
    ) {
        String email = authentication.getName();
        candidatoService.alterarSenha(email, dto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativo")
    public ResponseEntity<CandidatoDTO> alternarAtivo(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        String emailAdmin = authentication.getName();
        CandidatoDTO atualizado = candidatoService.alternarAtivo(id, emailAdmin);
        return ResponseEntity.ok(atualizado);
    }
}
