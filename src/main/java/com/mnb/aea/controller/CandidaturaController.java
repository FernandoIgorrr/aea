package com.mnb.aea.controller;

import com.mnb.aea.domain.dto.CandidaturaCadastroDTO;
import com.mnb.aea.domain.model.Candidatura;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.service.CandidaturaService;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/candidatura")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @PostMapping(value = "/cadastrar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Candidatura> cadastrarCandidatura(@ModelAttribute CandidaturaCadastroDTO dto,
            Authentication authentication) {
        try {
            Candidatura novaCandidatura = candidaturaService.cadastrar(
                    dto.anuncioId(),
                    dto.curriculo(),
                    authentication);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaCandidatura);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

    }

    @GetMapping("/minhas")
    public ResponseEntity<List<UUID>> listarMinhas(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(candidaturaService.listarIdsDasMinhasCandidaturas(usuario));
    }

    @DeleteMapping("/minhas/{anuncioId}")
    public ResponseEntity<Void> cancelar(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID anuncioId) {
        candidaturaService.cancelar(usuario, anuncioId);
        return ResponseEntity.noContent().build();
    }
}