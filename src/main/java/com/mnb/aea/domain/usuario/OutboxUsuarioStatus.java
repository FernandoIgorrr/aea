package com.mnb.aea.domain.usuario;

public enum OutboxUsuarioStatus {
    PENDENTE,   // gravado junto com a regra de negócio, esperando o relay
    PUBLICADO,  // o relay já publicou no RabbitMQ
    ERRO        // o relay desistiu depois de falhar (opcional: use se tiver limite de tentativas)
}