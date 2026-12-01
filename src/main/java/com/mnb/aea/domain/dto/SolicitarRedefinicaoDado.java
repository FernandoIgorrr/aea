package com.mnb.aea.domain.dto;

import com.mnb.aea.utils.Redefinicao;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SolicitarRedefinicaoDado(@NotBlank @Email String email, @NotBlank @Enumerated(EnumType.STRING) Redefinicao redefinicao ) {}