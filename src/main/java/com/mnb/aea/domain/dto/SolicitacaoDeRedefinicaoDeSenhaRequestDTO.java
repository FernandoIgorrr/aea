package com.mnb.aea.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SolicitacaoDeRedefinicaoDeSenhaRequestDTO(@NotBlank @Email String email) {
    
}
