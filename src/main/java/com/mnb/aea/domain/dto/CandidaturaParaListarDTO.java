package com.mnb.aea.domain.dto;

import java.time.OffsetDateTime;

import com.mnb.aea.domain.model.Candidatura;

public record CandidaturaParaListarDTO (
    Long id,
    CandidatoDTO candidato,
    String curriculoUrl,
    OffsetDateTime criadoEm
){

     public static CandidaturaParaListarDTO fromEntity(Candidatura candidatura) {
        return new CandidaturaParaListarDTO(
                candidatura.getId(),
                CandidatoDTO.fromEntity(candidatura.getCandidato()),
                candidatura.getCurriculoChave(),
                candidatura.getCriadoEm()
            
        );
    }
}
