package com.mnb.aea.domain.dto;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.mnb.aea.domain.model.Area;
import com.mnb.aea.domain.model.Candidato;

public record CandidatoDTO(
        Integer id,
        UUID usuarioId,
        String nome,
        String cpf,
        String email,
        String telefone,
        String cidade,
        Set<String> areasDeInteresse,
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
                candidato.getAreasDeInteresse().stream().map(Area::getNome).collect(Collectors.toSet()),
                candidato.getUsuario().isAtivo()
        );
    }
}