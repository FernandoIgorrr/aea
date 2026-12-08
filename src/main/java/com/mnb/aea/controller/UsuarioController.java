package com.mnb.aea.controller;

import java.time.Duration;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mnb.aea.domain.dto.SolicitarRedefinicaoDado;
import com.mnb.aea.exceptions.SolicitarRedefinicaoTipoErroException;
import com.mnb.aea.domain.dto.RedefinirDadoDTO;
import com.mnb.aea.infra.security.LimitadorDeTentativas;
import com.mnb.aea.service.UsuarioService;
import com.mnb.aea.utils.Redefinicao;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final LimitadorDeTentativas limitador;
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(UsuarioController.class);

    public UsuarioController(UsuarioService usuarioService, LimitadorDeTentativas limitador) {
        this.usuarioService = usuarioService;
        this.limitador = limitador;
    }

    @PostMapping("/solicitar-redefinicao")
    public ResponseEntity<Void> solicitarRedefinicaoDeSenha(
            @Valid @RequestBody SolicitarRedefinicaoDado dto,
            HttpServletRequest request) {

        String ip = request.getRemoteAddr();
        String email = dto.email().trim().toLowerCase();

        // Dois limites: um IP não pode disparar e-mails para muita gente,
        // e um mesmo e-mail não pode ser bombardeado de links.
        // O limite vale para qualquer e-mail, existindo ou não: não revela nada.
        boolean liberado = limitador.permitir("reset-ip:" + ip, 5, Duration.ofMinutes(15))
                && limitador.permitir("reset-email:" + email, 3, Duration.ofHours(1));

        if (!liberado) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        if (dto.redefinicao() == Redefinicao.SENHA) {
            usuarioService.solicitarRedefinicao(dto.email(), Redefinicao.SENHA);
        } else {
            throw new SolicitarRedefinicaoTipoErroException();
        }

        return ResponseEntity.noContent().build(); // sempre 204, o e-mail existindo ou não
    }

    @PostMapping("/solicitar-redefinicao-de-email")
    public ResponseEntity<Void> solicitarRedefinicaoDeEmail(
            Authentication authentication,
            HttpServletRequest request) {

        String ip = request.getRemoteAddr();
        String email = authentication.getName();

        // Dois limites: um IP não pode disparar e-mails para muita gente,
        // e um mesmo e-mail não pode ser bombardeado de links.
        // O limite vale para qualquer e-mail, existindo ou não: não revela nada.
        boolean liberado = limitador.permitir("reset-ip:" + ip, 5, Duration.ofMinutes(15))
                && limitador.permitir("reset-email:" + email, 3, Duration.ofHours(1));

        if (!liberado) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        usuarioService.solicitarRedefinicao(email, Redefinicao.EMAIL);

        return ResponseEntity.noContent().build(); // sempre 204, o e-mail existindo ou não
    }

    @GetMapping("/redefinir/validar")
    public ResponseEntity<Void> validarLink(@RequestParam String token) {
           
        
        var q = usuarioService.linkDeRedefinicaoEhValido(token);
        logger.info("Validando link de redefinição: token={}, válido={}", token, q);
                return q ? ResponseEntity.noContent().build()
                : ResponseEntity.badRequest().build();
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirDadoDTO dto) {
        usuarioService.redefinirDado(dto.token(), dto.novoDado(), Redefinicao.SENHA);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/redefinir-email")
    public ResponseEntity<Void> redefinirEmail(@Valid @RequestBody RedefinirDadoDTO dto) {
        usuarioService.redefinirDado(dto.token(), dto.novoDado(), Redefinicao.EMAIL);
        return ResponseEntity.noContent().build();
    }

}
