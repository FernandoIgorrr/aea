package com.mnb.aea.domain.dto;

import java.util.UUID;

import com.mnb.aea.domain.model.Candidato;

public record CandidatoDTO(
        Integer id,
        UUID usuarioId,
        String nome,
        String cpf,
        String email,
        String telefone,
        String cidade,
        String areaDeInteresse,
        boolean ativo
) {

    public static CandidatoDTO fromEntity(Candidato candidato) {
        return new CandidatoDTO(
                candidato.getId(),
                candidato.getUsuario().getId(),
                candidato.getUsuario().getNome(),
                candidato.getCpf(),
                candidato.getUsuario().getEmail(),
                candidato.getTelefone(),
                candidato.getCidade().getNome(),
                candidato.getAreaDeInteresse().getNome(),
                candidato.getUsuario().isAtivo()
        );
    }
}