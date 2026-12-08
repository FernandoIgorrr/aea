package com.mnb.aea.domain.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

public record CandidaturaCadastroDTO(
        @NotNull(message = "A vaga é obrigatória") UUID anuncioId,
        @NotNull(message = "O currículo é obrigatório") MultipartFile curriculo
){}
