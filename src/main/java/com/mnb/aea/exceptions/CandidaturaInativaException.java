package com.mnb.aea.exceptions;

public class CandidaturaInativaException extends RuntimeException {
    public CandidaturaInativaException() {
        super("Esta candidatura está inativa");
    }

    public CandidaturaInativaException(String message) {
        super(message);
    }
}
