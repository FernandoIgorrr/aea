package com.mnb.aea.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.domain.dto.AnuncioDeVagasCadastroDTO;
import com.mnb.aea.domain.dto.AnuncioDeVagasDTO;
import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.domain.model.Area;
import com.mnb.aea.domain.model.Cidade;
import com.mnb.aea.domain.model.Empregador;
import com.mnb.aea.domain.model.TipoDeContrato;
import com.mnb.aea.exceptions.AnuncioNotFoundException;
import com.mnb.aea.repository.AnuncioDeVagasRepository;
import com.mnb.aea.repository.AreaRepository;
import com.mnb.aea.repository.CidadeRepository;
import com.mnb.aea.repository.EmpregadorRepository;
import com.mnb.aea.repository.TipoDeContratoRepository;

import jakarta.transaction.Transactional;

@Service
public class AnuncioDeVagasService {

        private static final Logger log = LoggerFactory.getLogger(AnuncioDeVagasService.class);

        private final AnuncioDeVagasRepository anuncioDeVagasRepository;

        private final TipoDeContratoRepository tipoDeContratoRepository;
        private final CidadeRepository cidadeRepository;
        private final AreaRepository areaRepository;
        private final EmpregadorRepository empregadorRepository;

        public AnuncioDeVagasService(AnuncioDeVagasRepository anuncioDeVagasRepository,
                        TipoDeContratoRepository tipoDeContratoRepository,
                        CidadeRepository cidadeRepository,
                        AreaRepository areaRepository,
                        EmpregadorRepository empregadorRepository) {
                this.anuncioDeVagasRepository = anuncioDeVagasRepository;
                this.tipoDeContratoRepository = tipoDeContratoRepository;
                this.cidadeRepository = cidadeRepository;
                this.areaRepository = areaRepository;
                this.empregadorRepository = empregadorRepository;
        }

        public List<AnuncioDeVagasDTO> buscar(String keyword, String city, String contractType) {
                return anuncioDeVagasRepository
                                .buscar(keyword, city, contractType)
                                .stream()
                                .map(AnuncioDeVagasDTO::fromEntity)
                                .toList();
        }

        @Transactional
        public AnuncioDeVagasDTO cadastrar(AnuncioDeVagasCadastroDTO dto) {
                log.info("Iniciando cadastro de anúncio com Título: '{}'", dto.titulo());
                Cidade cidade = cidadeRepository.findById(dto.cidadeId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                                "Cidade inválida"));

                Area area = areaRepository.findById(dto.areaId())
                                .orElseThrow(() -> {
                                        log.error("Tentativa de cadastro com área ID inválida: {}", dto.areaId());
                                        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Área inválida");
                                });

                TipoDeContrato tipoDeContrato = tipoDeContratoRepository.findById(dto.tipoDeContratoId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                                "Tipo de contrato inválido"));

                Empregador empregador = empregadorRepository.findById(dto.empregadorId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                                "Empregador inválido"));

                // Usando setters para evitar erros de ordem de parâmetros no construtor
                AnuncioDeVagas anuncioDeVagas = new AnuncioDeVagas();
                anuncioDeVagas.setTitulo(dto.titulo());
                anuncioDeVagas.setDescricao(dto.descricao());
                anuncioDeVagas.setEmpregador(empregador);
                anuncioDeVagas.setQuantidadeDeVagas(dto.quantidadeDeVagas());
                anuncioDeVagas.setSalario(dto.salario());
                anuncioDeVagas.setTipoDeContrato(tipoDeContrato);
                anuncioDeVagas.setArea(area);
                anuncioDeVagas.setCidade(cidade);
                anuncioDeVagas.setRemoto(dto.remoto());
                anuncioDeVagas.setPublicadoEm(OffsetDateTime.now(ZoneOffset.UTC));
                anuncioDeVagas.setAtivo(true);

                AnuncioDeVagas salvo = anuncioDeVagasRepository.save(anuncioDeVagas);
                return AnuncioDeVagasDTO.fromEntity(salvo);
        }

        public List<AnuncioDeVagasDTO> listarVagasInativas() {
                return anuncioDeVagasRepository
                                .listarVagasInativas()
                                .stream()
                                .map(AnuncioDeVagasDTO::fromEntity)
                                .toList();
        }

        public AnuncioDeVagasDTO buscarPorId(UUID id) {
                AnuncioDeVagas anuncio = anuncioDeVagasRepository.findById(id)
                                .orElseThrow(AnuncioNotFoundException::new);
                return AnuncioDeVagasDTO.fromEntity(anuncio);
        }

        @Transactional
        public void desativarAnuncio(UUID anuncioId) {
                this.anuncioDeVagasRepository.findById(anuncioId).ifPresentOrElse(anuncio -> {
                        anuncio.setAtivo(false);

                }, () -> {
                        throw new AnuncioNotFoundException();
                });
        }

        @Transactional
        public void ativarAnuncio(UUID anuncioId) {
                this.anuncioDeVagasRepository.findById(anuncioId).ifPresentOrElse(anuncio -> {
                        anuncio.setAtivo(true);

                }, () -> {
                        throw new AnuncioNotFoundException();
                });
        }

        @Transactional
        public AnuncioDeVagas atualizar(AnuncioDeVagasCadastroDTO anuncioDeVagasCadastroDTO) {
                AnuncioDeVagas anuncio = this.anuncioDeVagasRepository.findById(anuncioDeVagasCadastroDTO.id())
                                .orElseThrow(AnuncioNotFoundException::new);

                anuncio = updateFromCadastroDTO(anuncio, anuncioDeVagasCadastroDTO);
                return anuncioDeVagasRepository.save(anuncio);
        }

        public static AnuncioDeVagas updateFromCadastroDTO(AnuncioDeVagas anuncio,
                        AnuncioDeVagasCadastroDTO anuncioDTO) {

                anuncio.setTitulo(anuncioDTO.titulo());
                anuncio.setDescricao(anuncioDTO.descricao());
                anuncio.setArea(new Area(anuncioDTO.areaId(), ""));
                anuncio.setCidade(new Cidade(anuncioDTO.cidadeId(), ""));
                anuncio.setRemoto(anuncioDTO.remoto());
                anuncio.setTipoDeContrato(new TipoDeContrato(anuncioDTO.tipoDeContratoId(), ""));
                anuncio.setEmpregador(new Empregador(anuncioDTO.empregadorId(), ""));
                anuncio.setQuantidadeDeVagas(anuncioDTO.quantidadeDeVagas());
                anuncio.setSalario(anuncioDTO.salario());

                return anuncio;
        }
}
