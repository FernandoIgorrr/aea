package com.mnb.aea.domain.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

public record CandidaturaCadastroDTO(
        @NotNull UUID anuncioId,
        @NotNull MultipartFile curriculo) {

}
