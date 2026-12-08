package com.mnb.aea.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirDadoDTO(@NotBlank String token, @NotBlank @Size(min = 8) String novoDado) {}