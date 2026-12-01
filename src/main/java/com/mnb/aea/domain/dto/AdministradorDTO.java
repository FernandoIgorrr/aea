package com.mnb.aea.domain.dto;

import com.mnb.aea.domain.model.Administrador;

public record AdministradorDTO(
        Short id,
        String nome,
        String email,
        String telefone
        ) {

    public static AdministradorDTO fromEntity(Administrador administrador) {
        return new AdministradorDTO(
                administrador.getId(),
                administrador.getUsuario().getNome(),
                administrador.getUsuario().getEmail(),
                administrador.getTelefone()
        );
    }
}
