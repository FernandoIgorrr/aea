package com.mnb.aea.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.time.ZoneOffset;
import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mnb.aea.domain.model.Area;
import com.mnb.aea.domain.model.Cidade;
import com.mnb.aea.domain.usuario.OutboxUsuario;
import com.mnb.aea.domain.usuario.OutboxUsuarioEventType;
import com.mnb.aea.domain.usuario.OutboxUsuarioStatus;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.domain.model.Candidato;
import com.mnb.aea.domain.dto.CandidatoDTO;
import com.mnb.aea.domain.dto.UsuarioEventoDTO;
import com.mnb.aea.domain.model.AdminAction;
import com.mnb.aea.repository.AreaRepository;
import com.mnb.aea.domain.usuario.UsuarioRole;
import com.mnb.aea.domain.model.LogAminAction;
import com.mnb.aea.domain.dto.AlterarSenhaDTO;
import com.mnb.aea.repository.CidadeRepository;
import com.mnb.aea.repository.UsuarioRepository;
import com.mnb.aea.utils.Redefinicao;

import tools.jackson.databind.ObjectMapper;

import com.mnb.aea.repository.CandidatoRepository;
import com.mnb.aea.exceptions.AreaNotFoundException;
import com.mnb.aea.exceptions.CPFJaExisteException;
import com.mnb.aea.domain.dto.CandidatoCadastroDTO;
import com.mnb.aea.domain.dto.CandidatoAtualizarDTO;
import com.mnb.aea.exceptions.EmailJaExisteExcpetion;
import com.mnb.aea.exceptions.UsuarioNotFoundException;
import com.mnb.aea.repository.LogDesativacaoRepository;
import com.mnb.aea.repository.OutboxUsuarioRepository;
import com.mnb.aea.domain.dto.CandidatoAtualizarPorUsuarioIdDTO;

@Service
public class CandidatoService {

    private final ObjectMapper objectMapper;
    private final AreaRepository areaRepository;
    private final PasswordEncoder passwordEncoder;
    private final CidadeRepository cidadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final CandidatoRepository candidatoRepository;
    private final LogDesativacaoRepository logDesativacaoRepository;
    private final OutboxUsuarioRepository outboxUsuarioRepository;

    public CandidatoService(
        ObjectMapper objectMapper,
        AreaRepository areaRepository,
        CidadeRepository cidadeRepository,
        UsuarioRepository usuarioRepository,
        CandidatoRepository candidatoRepository,
            LogDesativacaoRepository logDesativacaoRepository,
            PasswordEncoder passwordEncoder,
            OutboxUsuarioRepository outboxUsuarioRepository) {
        this.objectMapper = objectMapper;
                this.areaRepository = areaRepository;
                this.passwordEncoder = passwordEncoder;
                this.cidadeRepository = cidadeRepository;
                this.usuarioRepository = usuarioRepository;
                this.candidatoRepository = candidatoRepository;
        this.logDesativacaoRepository = logDesativacaoRepository;
        this.outboxUsuarioRepository = outboxUsuarioRepository;
    }

    @Transactional
    public CandidatoDTO cadastrar(CandidatoCadastroDTO dto) {

                OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);


        if (!validacaoCpf(dto.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
        }
        if (candidatoRepository.existsByCpf(dto.cpf())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");

        }
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        Cidade cidade = cidadeRepository.findById(dto.cidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cidade inválida"));

        Set<Area> areas = buscarAreas(dto.areasDeInteresseIds());

     

        // 1º: cria e salva o Usuario (login/autenticação)
        Usuario usuario = new Usuario(
                null,
                dto.nome(),
                dto.email(),
                passwordEncoder.encode(dto.senha()),
                true,
                UsuarioRole.CANDIDATO);
        usuario = usuarioRepository.save(usuario);

        // 2º: só agora monta o Candidato, com o Usuario já persistido (com id)
        Candidato candidato = new Candidato(
                null,
                usuario,
                dto.cpf(),
                dto.telefone(),
                cidade,
                areas,
                // dto.curriculoUrl(),
                OffsetDateTime.now(ZoneOffset.UTC));
        
        String payload = objectMapper.writeValueAsString(new UsuarioEventoDTO(usuario.getNome(), usuario.getEmail(),
                "", agora));

         // o envio do e-mail continua pelo outbox, como você já tinha
        OutboxUsuario outboxUsuario = new OutboxUsuario();
        outboxUsuario.setAggregateId(usuario.getId());
        outboxUsuario.setEventType(

       OutboxUsuarioEventType.EMAIL_DE_BOAS_VINDAS );
        outboxUsuario.setEmail(usuario.getEmail());
        outboxUsuario.setPayload(payload);
        //outboxUsuario.setToken(token);
        outboxUsuario.setStatus(OutboxUsuarioStatus.PENDENTE);
        outboxUsuarioRepository.save(outboxUsuario);

        Candidato salvo = candidatoRepository.save(candidato);
        return CandidatoDTO.fromEntity(salvo);
    }

    private Set<Area> buscarAreas(Set<Short> ids) {
    Set<Area> areas = new HashSet<>(areaRepository.findAllById(ids));

    if (areas.size() != ids.size()) {
        throw new AreaNotFoundException();
    }
    return areas;
}

    public List<CandidatoDTO> listar() {
        return candidatoRepository.findAll()
                .stream()
                .map(CandidatoDTO::fromEntity)
                .toList();
    }

    public static boolean validacaoCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return true;
        }

        // Deve ter 11 dígitos
        if (cpf.length() != 11) {
            return false;
        }

        // Não pode ser todos os dígitos iguais
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }

        try {
            int sum = 0;

            // Primeiro dígito verificador
            for (int i = 0; i < 9; i++) {
                int digit = cpf.charAt(i) - '0';
                sum += digit * (10 - i);
            }

            int firstCheck = (sum * 10) % 11;
            if (firstCheck == 10) {
                firstCheck = 0;
            }

            if (firstCheck != (cpf.charAt(9) - '0')) {
                return false;
            }

            // Segundo dígito verificador
            sum = 0;
            for (int i = 0; i < 10; i++) {
                int digit = cpf.charAt(i) - '0';
                sum += digit * (11 - i);
            }

            int secondCheck = (sum * 10) % 11;
            if (secondCheck == 10) {
                secondCheck = 0;
            }

            return secondCheck == (cpf.charAt(10) - '0');

        } catch (NumberFormatException e) {
            return false;
        }
    }

    public CandidatoDTO buscarPorEmail(String email) {
        Candidato candidato = candidatoRepository.findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidato não encontrado"));
        return CandidatoDTO.fromEntity(candidato);
    }

    public CandidatoDTO buscarPorUsuarioId(UUID usuarioId) {
        Candidato candidato = candidatoRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidato não encontrado"));
        return CandidatoDTO.fromEntity(candidato);
    }

    @Transactional
    public CandidatoDTO atualizarPorEmail(String email, CandidatoAtualizarDTO dto) {
        Candidato candidato = candidatoRepository.findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidato não encontrado"));

        if (!validacaoCpf(dto.cpf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
        }

        // Se o CPF mudou, verifica se já pertence a outro usuário
        if (!candidato.getCpf().equals(dto.cpf()) && candidatoRepository.existsByCpf(dto.cpf())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado por outro usuário");
        }

        Cidade cidade = cidadeRepository.findById(dto.cidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cidade inválida"));

         Set<Area> areas = buscarAreas(dto.areasDeInteresseIds());


        candidato.getUsuario().setNome(dto.nome());
        candidato.setCpf(dto.cpf());
        candidato.setTelefone(dto.telefone());
        candidato.setCidade(cidade);
        candidato.setAreasDeInteresse(areas);

        Candidato salvo = candidatoRepository.save(candidato);
        return CandidatoDTO.fromEntity(salvo);
    }

    @Transactional
    public void alterarSenha(String email, AlterarSenhaDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        if (!passwordEncoder.matches(dto.senhaAtual(), usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha atual está incorreta");
        }

        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public CandidatoDTO alternarAtivo(UUID id, String emailAdmin) {
        Usuario admin = usuarioRepository.findByEmail(emailAdmin)
                .orElseThrow(() -> new UsuarioNotFoundException("Admin não encontrado"));

        Candidato candidato = candidatoRepository.findByUsuarioId(id)
                .orElseThrow(() -> new UsuarioNotFoundException("Candidato não encontrado"));

        Usuario usuario = candidato.getUsuario();
        boolean novoAtivo = !usuario.isAtivo(); // true = não banido, false = banido
        usuario.setAtivo(novoAtivo);
        usuarioRepository.save(usuario);

        var log = new LogAminAction();

        var action = novoAtivo ? AdminAction.ATIVAR_CONTA : AdminAction.DESATIVAR_CONTA;

        log.setUsuario(candidato.getUsuario());
        log.setAdmin(admin);
        log.setAction(action);
        log.setCriadoEm(OffsetDateTime.now(ZoneOffset.UTC));

        // registra quem fez e o que foi feito
        logDesativacaoRepository.save(log);

        return CandidatoDTO.fromEntity(candidato);
    }

    @Transactional
    public void atualizarPorUsuarioId(String emailAdmin, CandidatoAtualizarPorUsuarioIdDTO dto) {

       
        Usuario admin = usuarioRepository.findByEmail(emailAdmin)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin não encontrado"));

        Candidato candidato = candidatoRepository.findByUsuarioId(dto.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidato não encontrado"));

        Cidade cidade = cidadeRepository.findById(dto.cidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cidade inválida"));

        Set<Area> areas = buscarAreas(dto.areasDeInteresseIds());


         if (usuarioRepository.existsByEmail(dto.email()) && !dto.email().equals(candidato.getUsuario().getEmail())) {
            throw new EmailJaExisteExcpetion();
        }
        if (candidatoRepository.existsByCpf(dto.cpf()) && !dto.cpf().equals(candidato.getCpf())) {
            throw new CPFJaExisteException();
        }

        candidato.getUsuario().setNome(dto.nome());
        candidato.setCpf(dto.cpf());
        candidato.setTelefone(dto.telefone());
        candidato.setCidade(cidade);
        candidato.setAreasDeInteresse(areas);
        candidato.getUsuario().setEmail(dto.email());

        var log = new LogAminAction();

        log.setUsuario(candidato.getUsuario());
        log.setAdmin(admin);
        log.setAction(AdminAction.ALTERAR_DADOS);
        log.setCriadoEm(OffsetDateTime.now(ZoneOffset.UTC));

        candidatoRepository.save(candidato);
        // registra quem fez e o que foi feito
        logDesativacaoRepository.save(log);

    }
}
