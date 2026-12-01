package com.mnb.aea.exceptions;

public class CandidatoNotFoundException extends RuntimeException{
    public CandidatoNotFoundException(){super("Candidato não encontrado");}
    public CandidatoNotFoundException(String message){super(message);}

}