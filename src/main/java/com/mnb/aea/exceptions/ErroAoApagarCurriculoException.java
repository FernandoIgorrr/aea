package com.mnb.aea.exceptions;

public class ErroAoApagarCurriculoException extends RuntimeException {
    public ErroAoApagarCurriculoException(){super("Falha ao apagar o currículo");}
    public ErroAoApagarCurriculoException(String message){super(message);}
}
