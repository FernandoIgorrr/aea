package com.mnb.aea.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.dto.AnuncioDeVagasCadastroDTO;
import com.mnb.aea.domain.dto.AnuncioDeVagasDTO;
import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.service.AnuncioDeVagasService;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/anuncios-de-vagas")
public class AnuncioDeVagasController {
    
    private final AnuncioDeVagasService anuncioDeVagasService;

    public AnuncioDeVagasController(AnuncioDeVagasService anuncioDeVagaService) {
        this.anuncioDeVagasService = anuncioDeVagaService;
    }

    @GetMapping
    public List<AnuncioDeVagasDTO> buscar(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String contractType
    ) {
        return anuncioDeVagasService.buscar(keyword, city, contractType);
    }

    @GetMapping("/inativas")
    public List<AnuncioDeVagasDTO> listarVagasInativas() {
        return anuncioDeVagasService.listarVagasInativas();
    }
    
    @GetMapping("/encerradas")
    public List<AnuncioDeVagasDTO> listarVagasEncerradas() {
        return anuncioDeVagasService.listarVagasEncerradas();
    }

    @GetMapping("/{id}")
    public AnuncioDeVagasDTO buscarPorId(@PathVariable UUID id) {
        return anuncioDeVagasService.buscarPorId(id);
    }
    
    @PatchMapping("/{anuncioId}/desativar") // Rota final: PATCH /anuncios/{id}/desativar
    public ResponseEntity<Void> desativarAnuncio(@PathVariable UUID anuncioId) {
        anuncioDeVagasService.desativarAnuncio(anuncioId);
        
        // Retorna HTTP 204 No Content indicando que a operação deu certo e não precisa retornar corpo
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{anuncioId}/ativar") // Rota final: PATCH /anuncios/{id}/ativar
    public ResponseEntity<Void> ativarAnuncio(@PathVariable UUID anuncioId) {
        anuncioDeVagasService.ativarAnuncio(anuncioId);
        
        // Retorna HTTP 204 No Content indicando que a operação deu certo e não precisa retornar corpo
        return ResponseEntity.noContent().build();
    }

     @PatchMapping("/{anuncioId}/encerrar") // Rota final: PATCH /anuncios/{id}/encerrar
    public ResponseEntity<Void> encerrarAnuncio(@PathVariable UUID anuncioId) {
        anuncioDeVagasService.encerrarAnuncio(anuncioId);
        
        // Retorna HTTP 204 No Content indicando que a operação deu certo e não precisa retornar corpo
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<AnuncioDeVagasDTO> cadastrar(@Valid @RequestBody AnuncioDeVagasCadastroDTO dto) {
        AnuncioDeVagasDTO anuncioDeVagasCriado = anuncioDeVagasService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(anuncioDeVagasCriado);
    }

    @PutMapping("/atualizar")
    public ResponseEntity<AnuncioDeVagas> atualizar(@Valid @RequestBody AnuncioDeVagasCadastroDTO dto){
        var anuncioDeVagasAtualizado = anuncioDeVagasService.atualizar(dto);
        return ResponseEntity.ok(anuncioDeVagasAtualizado);
    }
    
}