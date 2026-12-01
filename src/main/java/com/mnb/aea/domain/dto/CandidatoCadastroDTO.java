package com.mnb.aea.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record CandidatoCadastroDTO(

        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotBlank (message = "CPF é obrigatório")
        @Size(min = 11, max = 11, message = "CPF deve ter exatamente 11 caracteres")
        String cpf,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
        String senha,

        @NotBlank(message = "Telefone é obrigatório")
        String telefone,

        @NotNull(message = "Cidade é obrigatória")
        Short cidadeId,

        @NotNull(message = "Área de interesse é obrigatória")
        Short areaDeInteresseId

        // Opcional no cadastro — pode ser enviado depois, separado (upload de arquivo)
       // String curriculoUrl
) {
}