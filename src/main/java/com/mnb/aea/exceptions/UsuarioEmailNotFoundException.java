package com.mnb.aea.exceptions;

public class UsuarioEmailNotFoundException extends RuntimeException{
    public UsuarioEmailNotFoundException(){super("Usuario com esse email não encontrado");}
    public UsuarioEmailNotFoundException(String message){super(message);}

}