package com.mnb.aea.domain.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.domain.model.AnuncioStatus;


public record AnuncioDeVagasDTO(
        UUID id,
        String titulo,
        String descricao,
        String area,
        String cidade,
        Boolean remoto,
        String tipoDeContrato,
        String empregador,
        OffsetDateTime publicadoEm,
        AnuncioStatus status,
        Double salario,
        Short quantidadeDeVagas

) {

    public static AnuncioDeVagasDTO fromEntity(AnuncioDeVagas anuncio) {
        return new AnuncioDeVagasDTO(
                anuncio.getId(),
                anuncio.getTitulo(),
                anuncio.getDescricao(),
                anuncio.getArea().getNome(),
                anuncio.getCidade().getNome(),
                anuncio.getRemoto(),
                anuncio.getTipoDeContrato().getNome(),
                anuncio.getEmpregador().getNome(),
                anuncio.getPublicadoEm(),
                anuncio.getStatus(),
                anuncio.getSalario(),
                anuncio.getQuantidadeDeVagas()
        );
    }
}