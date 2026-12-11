package com.mnb.aea.service;

import com.mnb.aea.domain.dto.CandidaturaParaListarDTO;
import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.domain.model.AnuncioStatus;
import com.mnb.aea.domain.model.Candidato;
import com.mnb.aea.domain.model.Candidatura;
import com.mnb.aea.domain.model.CandidaturaApagada;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.exceptions.AnuncioNotFoundException;
import com.mnb.aea.exceptions.CandidaturaInativaException;
import com.mnb.aea.exceptions.ErroAoApagarCurriculoException;
import com.mnb.aea.exceptions.ErroAoSalvarCurriculoException;
import com.mnb.aea.repository.AnuncioDeVagasRepository;
import com.mnb.aea.repository.CandidatoRepository;
import com.mnb.aea.repository.CandidaturaApagadaRepository;
import com.mnb.aea.repository.CandidaturaRepository;
import com.mnb.aea.utils.ArmazenamentoDeArquivos;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.model.S3Exception;

import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CandidaturaService {

    private static final Logger log = LoggerFactory.getLogger(CandidaturaService.class);

    private final CandidaturaRepository candidaturaRepository;
    private final AnuncioDeVagasRepository vagaRepository;
    private final CandidatoRepository candidatoRepository;
    private final CandidaturaApagadaRepository candidaturaApagadaRepository;
    private final ArmazenamentoDeArquivos armazenamento;

    // Pasta onde os currículos serão salvos localmente no servidor
    @Value("${DIRETORIO_UPLOAD}")
    private String diretorioUpload;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
            AnuncioDeVagasRepository vagaRepository,
            CandidatoRepository candidatoRepository,
            CandidaturaApagadaRepository candidaturaApagadaRepository,
            ArmazenamentoDeArquivos armazenamento) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.candidatoRepository = candidatoRepository;
        this.candidaturaApagadaRepository = candidaturaApagadaRepository;
        this.armazenamento = armazenamento;
    }

    @Transactional
    public void cadastrar(Usuario usuarioLogado, UUID anuncioId, MultipartFile curriculo) {
        // 400, e não 403, para o front não confundir com "sessão expirada"
        Candidato candidato = candidatoRepository.findByUsuarioId(usuarioLogado.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Somente candidatos podem se candidatar"));

        AnuncioDeVagas anuncio = vagaRepository.findById(anuncioId)
                .orElseThrow(AnuncioNotFoundException::new);
        if (!AnuncioStatus.ATIVO.equals(anuncio.getStatus())) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta vaga não está mais aberta");
        }

        if (candidaturaRepository.existsByCandidatoIdAndAnuncioDeVagasId(candidato.getId(), anuncioId)) {
            throw new CandidaturaInativaException();
        }
        // 1º sobe o arquivo (o salvar já valida que é PDF)
        String chave;
        try {
    chave = armazenamento.salvar(curriculo);

} catch (S3Exception e) {
    // o servidor respondeu com erro: bucket, permissão, credencial...
    log.error("Armazenamento recusou o arquivo: status={}, codigo={}",
            e.statusCode(), e.awsErrorDetails().errorCode(), e);
    throw new ErroAoSalvarCurriculoException("Não foi possível salvar o currículo", e);

} catch (SdkException e) {
    // não chegou a ser respondido: rede, timeout, credencial ausente, configuração
    log.error("Falha de comunicação com o armazenamento", e);
    throw new ErroAoSalvarCurriculoException("Não foi possível salvar o currículo", e);

} catch (IOException e) {
    log.error("Falha ao ler o arquivo enviado", e);
    throw new ErroAoSalvarCurriculoException("Não foi possível salvar o currículo", e);
}

        // Se o banco falhar daqui em diante, apaga o arquivo para ele não ficar órfão
        // no bucket.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != TransactionSynchronization.STATUS_COMMITTED) {

                    try {
                        armazenamento.apagar(chave);
                    } catch (Exception e) {
                        throw new ErroAoApagarCurriculoException();
                    }
                }
            }
        });

        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato);
        candidatura.setAnuncioDeVagas(anuncio);
        candidatura.setCurriculoChave(chave);
        candidatura.setCriadoEm(OffsetDateTime.now(ZoneOffset.UTC));

        try {
            candidaturaRepository.saveAndFlush(candidatura);
        } catch (DataIntegrityViolationException e) {
            // dois cliques ao mesmo tempo: quem perdeu a corrida cai aqui
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já se candidatou a esta vaga");
        }

    }

    @Transactional(readOnly = true)
    public List<UUID> listarIdsDasMinhasCandidaturas(Usuario usuarioLogado) {
        return candidaturaRepository.findAnuncioIdsByUsuarioId(usuarioLogado.getId());
    }


    @Transactional(readOnly = true)
    public List<UUID> listarIdsDasMinhasCandidaturasAbertas(Usuario usuarioLogado) {
       var lista1 = candidaturaRepository.findAnuncioIdsByUsuarioIdAndAnuncioDeVagasStatus(usuarioLogado.getId(), AnuncioStatus.ATIVO);
       var lista2 = candidaturaRepository.findAnuncioIdsByUsuarioIdAndAnuncioDeVagasStatus(usuarioLogado.getId(), AnuncioStatus.INATIVO);
       lista1.addAll(lista2);
       return lista1;
    }

    @Transactional
    public void cancelar(Usuario usuarioLogado, UUID anuncioId) {
        Candidatura candidatura = candidaturaRepository
                .buscarDoUsuarioNaVaga(usuarioLogado.getId(), anuncioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidatura não encontrada"));

        String caminhoDoCurriculo = candidatura.getCurriculoChave();

        CandidaturaApagada candidaturaApagada = new CandidaturaApagada(
                candidatura.getId(),
                candidatura.getAnuncioDeVagas(),
                candidatura.getCandidato(),
                null);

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

    @Transactional(readOnly = true)
    public List<CandidaturaParaListarDTO> listarCandidaturasPorAnuncio(UUID anuncioId) {
        return candidaturaRepository.findByAnuncioDeVagasId(anuncioId).stream()
                .map(CandidaturaParaListarDTO::fromEntity).toList();
    }
}