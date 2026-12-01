package com.mnb.aea.exceptions;

public class CPFJaExisteException extends RuntimeException {
    public CPFJaExisteException(){super("O CPF já existe");}
    public CPFJaExisteException(String message){super(message);}

    
}
