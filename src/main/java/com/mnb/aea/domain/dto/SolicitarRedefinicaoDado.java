package com.mnb.aea.domain.dto;

import com.mnb.aea.utils.Redefinicao;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SolicitarRedefinicaoDado(
    @NotBlank @Email String email, 
    @NotNull Redefinicao redefinicao 
) {}