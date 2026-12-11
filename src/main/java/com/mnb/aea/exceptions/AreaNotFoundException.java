package com.mnb.aea.exceptions;

public class AreaNotFoundException extends RuntimeException {
     public AreaNotFoundException(){super("Área não encontrada");}
    public AreaNotFoundException(String message){super(message);}
    
}
