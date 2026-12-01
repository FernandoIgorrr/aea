package com.mnb.aea.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.domain.usuario.OutboxUsuario;
import com.mnb.aea.domain.usuario.OutboxUsuarioEventType;
import com.mnb.aea.domain.usuario.OutboxUsuarioStatus;
import com.mnb.aea.domain.dto.UsuarioEventoDTO;
import com.mnb.aea.domain.model.TokenRedefinicao;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.repository.OutboxUsuarioRepository;
import com.mnb.aea.repository.TokenRedefinicaoRepository;
import com.mnb.aea.repository.UsuarioRepository;
import com.mnb.aea.utils.Redefinicao;

import tools.jackson.databind.ObjectMapper;

@Service
public class UsuarioService {

    private static final long VALIDADE_DO_LINK_EM_MINUTOS = 5;

    private final OutboxUsuarioRepository outboxUsuarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final TokenRedefinicaoRepository tokenRedefinicaoRepository;

    public UsuarioService(OutboxUsuarioRepository outboxUsuarioRepository,
            UsuarioRepository usuarioRepository,
            TokenRedefinicaoRepository tokenRedefinicaoRepository,
            TokenService tokenService,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper) {
        this.outboxUsuarioRepository = outboxUsuarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.tokenRedefinicaoRepository = tokenRedefinicaoRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
    }

    // ---------- 1) Pedido ("Esqueci minha senha") ----------

    @Transactional
    public void solicitarRedefinicao(String email, Redefinicao redefinicao) {
        // Não revela se o e-mail existe: se não existir, simplesmente não faz nada.
        // (Antes lançava UsuarioEmailNotFoundException, o que deixava qualquer pessoa
        // descobrir quais e-mails estão cadastrados.)
        usuarioRepository.findByEmail(email).ifPresent(usuario -> criarLinkDeRedefinicao(usuario, redefinicao));
    }

    private void criarLinkDeRedefinicao(Usuario usuario, Redefinicao redefinicao) {
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);

        // só o link mais recente vale
        tokenRedefinicaoRepository.invalidarPendentes(usuario.getId(), agora);

        // token aleatório; no banco vai só o hash dele
        String token = tokenService.gerarTokenDeRedefinicao();

        var registro = new TokenRedefinicao();

        registro.setUsuario(usuario);
        registro.setTokenHash(tokenService.hash(token));
        registro.setTipo(redefinicao);
        registro.setExpiraEm(agora.plusMinutes(VALIDADE_DO_LINK_EM_MINUTOS));
        tokenRedefinicaoRepository.save(registro);

        String payload = objectMapper.writeValueAsString(new UsuarioEventoDTO(usuario.getNome(), usuario.getEmail(),
                tokenService.gerarLinkDeRedefinicao(token,redefinicao), agora));

        // o envio do e-mail continua pelo outbox, como você já tinha
        OutboxUsuario outboxUsuario = new OutboxUsuario();
        outboxUsuario.setAggregateId(usuario.getId());
        outboxUsuario.setEventType(

                redefinicao == Redefinicao.SENHA ?

                        OutboxUsuarioEventType.REDEFINICAO_DE_SENHA : OutboxUsuarioEventType.REDEFINICAO_DE_EMAIL);
        outboxUsuario.setEmail(usuario.getEmail());
        outboxUsuario.setPayload(payload);
        outboxUsuario.setToken(token);
        outboxUsuario.setStatus(OutboxUsuarioStatus.PENDENTE);
        outboxUsuarioRepository.save(outboxUsuario);
    }

    // ---------- 2) A página do front pergunta se o link ainda vale ----------

    @Transactional(readOnly = true)
    public boolean linkDeRedefinicaoEhValido(String token) {
        return tokenRedefinicaoRepository.existsByTokenHashAndUsadoEmIsNullAndExpiraEmAfter(
                tokenService.hash(token), OffsetDateTime.now(ZoneOffset.UTC));
    }

    // ---------- 3) Troca a senha e queima o link ----------

    @Transactional
    public void redefinirDado(String token, String dado, Redefinicao redefinicao) {
        String tokenHash = tokenService.hash(token);

        // Consome o link. Se não achou um link válido (inexistente, usado ou expirado),
        // para aqui.
        // 400 (e não 401/403) para o front não confundir com "sessão expirada".
        int consumidos = tokenRedefinicaoRepository.marcarComoUsado(
                tokenHash, OffsetDateTime.now(ZoneOffset.UTC));

        if (consumidos == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido, expirado ou já utilizado");
        }

        Usuario usuario = tokenRedefinicaoRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido"))
                .getUsuario();

        // Tudo na mesma transação: se salvar a senha falhar, o link NÃO fica queimado.
        if(redefinicao == Redefinicao.SENHA){
            usuario.setSenha(passwordEncoder.encode(dado));
        }
        else if(redefinicao == Redefinicao.EMAIL){
            usuario.setEmail(dado);
        }

        usuarioRepository.save(usuario);
    }
}