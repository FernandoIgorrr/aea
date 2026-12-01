package com.mnb.aea.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CandidatoAtualizarDTO(
    @NotBlank(message = "O nome é obrigatório")
    String nome,

    @NotBlank(message = "O CPF é obrigatório")
    String cpf,

    @NotBlank(message = "O telefone é obrigatório")
    String telefone,

    @NotNull(message = "A cidade é obrigatória")
    Short cidadeId,

    @NotNull(message = "A área de interesse é obrigatória")
    Short areaDeInteresseId
) {}