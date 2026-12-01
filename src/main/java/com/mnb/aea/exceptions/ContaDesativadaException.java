package com.mnb.aea.exceptions;

public class ContaDesativadaException extends RuntimeException {

    public ContaDesativadaException() { super("Esta conta está desativada");}
    public ContaDesativadaException(String message) {super(message);}
    
}
