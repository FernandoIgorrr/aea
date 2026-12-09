package com.mnb.aea.exceptions;

public class EncerrarAnuncioAtivoErroException extends RuntimeException {

    public EncerrarAnuncioAtivoErroException(){super("Anúncio ativo não pode ser encerrado");}
    public EncerrarAnuncioAtivoErroException(String message){super(message);}
    
}
