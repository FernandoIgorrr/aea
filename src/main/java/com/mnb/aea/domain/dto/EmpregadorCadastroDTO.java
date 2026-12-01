package com.mnb.aea.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record EmpregadorCadastroDTO(
    @NotBlank (message = "Um nome é obrigatório")
    String nome
) {
    
}
