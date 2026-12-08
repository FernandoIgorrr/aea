package com.mnb.aea.exceptions;

public class ErroAoSalvarCurriculoException extends RuntimeException {
   
    public ErroAoSalvarCurriculoException(){super("Falha ao salvar o currículo");}
    public ErroAoSalvarCurriculoException(String message){super(message);}
}
