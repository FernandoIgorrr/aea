package com.mnb.aea.controller;

import com.mnb.aea.domain.dto.CandidaturaCadastroDTO;
import com.mnb.aea.domain.dto.CandidaturaParaListarDTO;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.service.CandidaturaService;
import com.mnb.aea.service.CurriculoService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/candidatura")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;
    private final CurriculoService curriculoService;

    public CandidaturaController(CandidaturaService candidaturaService, CurriculoService curriculoService) {
        this.candidaturaService = candidaturaService;
        this.curriculoService = curriculoService;
    }

    @PostMapping(value = "/cadastrar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> cadastrar(
            @Valid @ModelAttribute CandidaturaCadastroDTO dto,
            @AuthenticationPrincipal Usuario usuario) {
        candidaturaService.cadastrar(usuario, dto.anuncioId(), dto.curriculo());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/minhas")
    public ResponseEntity<List<UUID>> listarMinhas(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(candidaturaService.listarIdsDasMinhasCandidaturas(usuario));
    }

    @GetMapping("/minhas/abertas")
    public ResponseEntity<List<UUID>> listarMinhasAbertas(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(candidaturaService.listarIdsDasMinhasCandidaturasAbertas(usuario));
    }

    @DeleteMapping("/minhas/{anuncioId}")
    public ResponseEntity<Void> cancelar(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID anuncioId) {
        candidaturaService.cancelar(usuario, anuncioId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/listar-por-anuncio/{anuncioId}")
    public ResponseEntity<List<CandidaturaParaListarDTO>> listarCandidaturasPorAnuncio(@PathVariable UUID anuncioId) {
        List<CandidaturaParaListarDTO> candidaturas = candidaturaService.listarCandidaturasPorAnuncio(anuncioId);
        return ResponseEntity.ok(candidaturas);
    }

    @GetMapping("/{id}/curriculo")
    public ResponseEntity<Resource> baixarCurriculo(@PathVariable Integer id) {
        CurriculoService.CurriculoAberto curriculo = curriculoService.abrirCurriculo(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(curriculo.nomeDoArquivo(), StandardCharsets.UTF_8)
                                .build().toString())
                .body(new InputStreamResource(curriculo.conteudo()));
    }

    @GetMapping("/listar-por-anuncio/{anuncioId}/curriculos/zip")
    public void baixarTodosOsCurriculos(@PathVariable UUID anuncioId, HttpServletResponse response)
            throws IOException {
        List<CurriculoService.Curriculo> curriculos = curriculoService.listarCurriculosDoAnuncio(anuncioId);

        response.setContentType("application/zip");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename("curriculos.zip").build().toString());

        curriculoService.escreverZip(curriculos, response.getOutputStream());
    }
}