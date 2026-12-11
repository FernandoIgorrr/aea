package com.mnb.aea.domain.dto;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CandidatoAtualizarPorUsuarioIdDTO(

    @NotNull  (message = "O id é obrigatório")
    UUID usuarioId,

    @NotBlank(message = "O nome é obrigatório")
    String nome,

    @NotBlank(message = "O CPF é obrigatório")
    String cpf,

    @NotBlank (message = "O email é obrigatório")
    @Email (message = "O email deve ser válido")
    String email,

    @NotBlank(message = "O telefone é obrigatório")
    String telefone,

    @NotNull(message = "A cidade é obrigatória")
    Short cidadeId,

    @NotEmpty(message = "Selecione ao menos uma área de interesse") @Size(max = 10, message = "Selecione no máximo 10 áreas") 
    Set<@NotNull Short> areasDeInteresseIds
) {
    
}
