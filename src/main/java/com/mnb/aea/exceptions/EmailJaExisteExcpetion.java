package com.mnb.aea.exceptions;

public class EmailJaExisteExcpetion extends RuntimeException {

    public EmailJaExisteExcpetion(){super("O Email já existe");}
    public EmailJaExisteExcpetion(String message){super(message);}

    
}
