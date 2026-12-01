package com.mnb.aea.domain.dto;

import java.time.OffsetDateTime;

public record UsuarioEventoDTO(
        String nome,
        String email,
        String linkDeRedefinicao,
        OffsetDateTime createdAt
) {
}
