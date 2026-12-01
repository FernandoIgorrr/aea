package com.mnb.aea.exceptions;

public class SolicitarRedefinicaoTipoErroException extends  RuntimeException{
      public SolicitarRedefinicaoTipoErroException(){super("Não foi possível encontrar o tipo da solicitação de redefinição de dados");}
    public SolicitarRedefinicaoTipoErroException(String message){super(message);}
}
