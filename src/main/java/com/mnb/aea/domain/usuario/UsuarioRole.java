package com.mnb.aea.domain.usuario;

public enum UsuarioRole {
    ADMINISTRADOR("administrador"),
    CANDIDATO("candidato");

    private final String role;

    UsuarioRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
