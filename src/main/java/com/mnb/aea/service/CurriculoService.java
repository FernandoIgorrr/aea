package com.mnb.aea.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.domain.model.Candidatura;
import com.mnb.aea.repository.CandidaturaRepository;
import com.mnb.aea.utils.ArmazenamentoDeArquivos;

@Service
public class CurriculoService {

    private static final Logger log = LoggerFactory.getLogger(CurriculoService.class);

    // Um currículo da lista: como o arquivo deve se chamar e a chave dele no armazenamento (S3/RustFS).
    public record Curriculo(String nomeDoArquivo, String chave) {
    }

    // Um currículo já aberto para leitura. Quem recebe precisa fechar o conteúdo.
    public record CurriculoAberto(String nomeDoArquivo, InputStream conteudo) {
    }

    private final CandidaturaRepository candidaturaRepository;
    private final ArmazenamentoDeArquivos armazenamento;

    public CurriculoService(CandidaturaRepository candidaturaRepository, ArmazenamentoDeArquivos armazenamento) {
        this.candidaturaRepository = candidaturaRepository;
        this.armazenamento = armazenamento;
    }

    // ---------- Um currículo ----------

    @Transactional(readOnly = true)
    public CurriculoAberto abrirCurriculo(Integer candidaturaId) {
        Candidatura candidatura = candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada"));

        Curriculo curriculo = montarCurriculo(candidatura)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Esta candidatura não tem currículo"));

        // o banco só é usado até aqui; o download em si fala só com o armazenamento
        try{
        return new CurriculoAberto(curriculo.nomeDoArquivo(), armazenamento.ler(curriculo.chave()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao abrir o currículo", e);
        }
    }

    // ---------- Todos os currículos de uma vaga ----------

    // Lê os nomes dentro da transação. Depois, na hora de montar o ZIP, não
    // dependemos mais do banco, só dos arquivos.
    @Transactional(readOnly = true)
    public List<Curriculo> listarCurriculosDoAnuncio(UUID anuncioId) {
        List<Curriculo> curriculos = candidaturaRepository.findByAnuncioDeVagasId(anuncioId).stream()
                .map(this::montarCurriculo)
                .flatMap(Optional::stream)
                .toList();

        if (curriculos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum currículo encontrado para esta vaga");
        }
        return curriculos;
    }

    public void escreverZip(List<Curriculo> curriculos, OutputStream saida) throws IOException {
        Set<String> nomesUsados = new HashSet<>();
        List<String> naoIncluidos = new ArrayList<>();

        try (ZipOutputStream zip = new ZipOutputStream(saida)) {
            for (Curriculo curriculo : curriculos) {
                String nomeNoZip = nomeUnico(curriculo.nomeDoArquivo(), nomesUsados);

                // Se um arquivo falhar (sumiu do bucket, erro de rede...), o ZIP continua com os
                // outros e o problema é avisado dentro do próprio ZIP, para ninguém mandar
                // um pacote incompleto para a empresa sem saber.
                try (InputStream conteudo = armazenamento.ler(curriculo.chave())) {
                    zip.putNextEntry(new ZipEntry(nomeNoZip));
                    conteudo.transferTo(zip);
                    zip.closeEntry();
                } catch (RuntimeException e) {
                    log.warn("Currículo {} não entrou no ZIP", curriculo.chave(), e);
                    naoIncluidos.add(nomeNoZip);
                }
            }

            if (!naoIncluidos.isEmpty()) {
                zip.putNextEntry(new ZipEntry("ATENÇÃO - currículos que não foram incluídos.txt"));
                zip.write(("Estes currículos não puderam ser incluídos neste ZIP:\n\n- "
                        + String.join("\n- ", naoIncluidos)).getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
    }

    // ---------- Auxiliares ----------

    // Vazio se a candidatura não tem arquivo guardado.
    private Optional<Curriculo> montarCurriculo(Candidatura candidatura) {
        String chave = candidatura.getCurriculoChave(); // agora guarda a chave do S3, não um caminho de disco
        if (chave == null || chave.isBlank()) {
            return Optional.empty();
        }

        String nome = "Currículo - " + nomeSeguro(candidatura.getCandidato().getUsuario().getNome()) + ".pdf";
        return Optional.of(new Curriculo(nome, chave));
    }

    private String nomeSeguro(String nome) {
        String limpo = nome == null ? "" : nome.replaceAll("[\\\\/:*?\"<>|]", "").trim();
        return limpo.isEmpty() ? "candidato" : limpo;
    }

    // Duas pessoas com o mesmo nome não podem sobrescrever uma à outra dentro do ZIP.
    private String nomeUnico(String nome, Set<String> usados) {
        if (usados.add(nome)) {
            return nome;
        }

        String base = nome.substring(0, nome.length() - ".pdf".length());
        int contador = 2;
        String candidato;
        do {
            candidato = base + " (" + contador++ + ").pdf";
        } while (!usados.add(candidato));

        return candidato;
    }
}