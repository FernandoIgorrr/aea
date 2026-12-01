package com.mnb.aea.domain.dto;

import java.util.UUID;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnuncioDeVagasCadastroDTO(
    @Nullable
    UUID id,

    @NotBlank(message = "Um título é obrigatório")
    String titulo,

    @NotBlank(message = "Descrição é obrigatória")
    String descricao,

    @NotNull(message = "Empregador é obrigatório")
    Short empregadorId,

    @NotNull(message = "Quantidade de vagas é obrigatória")
    Short quantidadeDeVagas,

    @NotNull(message = "Salário é obrigatório")
    Double salario,

    @NotNull(message = "Tipo de contrato é obrigatório")
    Short tipoDeContratoId,
    
    @NotNull(message = "Área é obrigatória")
    Short areaId,
    
    @NotNull(message = "Cidade é obrigatória")
    Short cidadeId,
    
    @NotNull(message = "O campo remoto é obrigatório")
    Boolean remoto
) {}
