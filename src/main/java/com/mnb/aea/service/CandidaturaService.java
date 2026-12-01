package com.mnb.aea.service;

import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.domain.model.Candidato;
import com.mnb.aea.domain.model.Candidatura;
import com.mnb.aea.domain.model.CandidaturaApagada;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.exceptions.AnuncioNotFoundException;
import com.mnb.aea.exceptions.CandidatoNotFoundException;
import com.mnb.aea.repository.AnuncioDeVagasRepository;
import com.mnb.aea.repository.CandidatoRepository;
import com.mnb.aea.repository.CandidaturaApagadaRepository;
import com.mnb.aea.repository.CandidaturaRepository;

import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;


@Service
public class CandidaturaService {

    private static final Logger log = LoggerFactory.getLogger(CandidaturaService.class);

    private final CandidaturaRepository candidaturaRepository;
    private final AnuncioDeVagasRepository vagaRepository;
    private final CandidatoRepository candidatoRepository;
    private final CandidaturaApagadaRepository candidaturaApagadaRepository;

    // Pasta onde os currículos serão salvos localmente no servidor
    @Value("${DIRETORIO_UPLOAD}")
    private String diretorioUpload;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
            AnuncioDeVagasRepository vagaRepository,
            CandidatoRepository candidatoRepository,
            CandidaturaApagadaRepository candidaturaApagadaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.candidatoRepository = candidatoRepository;
        this.candidaturaApagadaRepository = candidaturaApagadaRepository;
    }

    @Transactional
    public Candidatura cadastrar(UUID anuncioVagaId, MultipartFile arquivoPdf, Authentication authentication)
            throws IOException {

        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();

        UUID usuarioId = usuarioLogado.getId();

        // 1. Validar se a vaga e o candidato existem
        AnuncioDeVagas vaga = vagaRepository.findById(anuncioVagaId)
                .orElseThrow(AnuncioNotFoundException::new);

        Candidato candidato = candidatoRepository.findByUsuarioId(usuarioId)
                .orElseThrow(CandidatoNotFoundException::new);

        // 2. Garantir que a pasta de uploads existe
        Path caminhoDiretorio = Paths.get(diretorioUpload);
        if (!Files.exists(caminhoDiretorio)) {
            Files.createDirectories(caminhoDiretorio);
        }

        // 3. Gerar um nome único para o arquivo para evitar conflitos (ex:
        // IDvaga_IDcandidato_nomeoriginal.pdf)
        String nomeOriginal = arquivoPdf.getOriginalFilename();
        String nomeArquivoUnico = UUID.randomUUID() + "_" + nomeOriginal;

        Path caminhoCompleto = caminhoDiretorio.resolve(nomeArquivoUnico);
        
        log.warn("Caminho do currículo {}", caminhoCompleto);

        // 4. Copiar o arquivo recebido para a pasta física do servidor
        Files.copy(arquivoPdf.getInputStream(), caminhoCompleto, StandardCopyOption.REPLACE_EXISTING);

        // 5. Definir a URL ou caminho que será salvo no banco de dados
        String urlOuCaminho = diretorioUpload + nomeArquivoUnico;

        // 6. Criar e salvar a entidade Candidatura
        Candidatura candidatura = new Candidatura(null, vaga, candidato, urlOuCaminho, null);

        return candidaturaRepository.save(candidatura);
    }

    @Transactional(readOnly = true)
    public List<UUID> listarIdsDasMinhasCandidaturas(Usuario usuarioLogado) {
        return candidaturaRepository.findAnuncioIdsByUsuarioId(usuarioLogado.getId());
    }

    @Transactional
    public void cancelar(Usuario usuarioLogado, UUID anuncioId) {
        Candidatura candidatura = candidaturaRepository
                .buscarDoUsuarioNaVaga(usuarioLogado.getId(), anuncioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidatura não encontrada"));

        String caminhoDoCurriculo = candidatura.getCurriculoUrl();

        CandidaturaApagada candidaturaApagada = new CandidaturaApagada(
            candidatura.getId(),
            candidatura.getAnuncioDeVagas(),
            candidatura.getCandidato(),
           null
        );

        candidaturaApagadaRepository.save(candidaturaApagada);
        candidaturaRepository.delete(candidatura);

        // O PDF só é apagado depois que o banco confirma (commit).
        // Se o banco falhar, a candidatura continua com o arquivo dela.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apagarArquivo(caminhoDoCurriculo);
            }
        });
    }

    private void apagarArquivo(String caminho) {
        if (caminho == null || caminho.isBlank())
            return;
        try {
            Files.deleteIfExists(Path.of(caminho));
        } catch (IOException e) {
            // a candidatura já foi apagada; fica o registro para limpar o arquivo depois
           log.warn("Não foi possível apagar o currículo {}", caminho, e);
        }
    }
}