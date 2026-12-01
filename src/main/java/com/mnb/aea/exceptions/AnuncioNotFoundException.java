package com.mnb.aea.exceptions;

public class AnuncioNotFoundException extends RuntimeException{
    public AnuncioNotFoundException(){super("Anuncio de vaga não encontrada");}
    public AnuncioNotFoundException(String message){super(message);}

}
