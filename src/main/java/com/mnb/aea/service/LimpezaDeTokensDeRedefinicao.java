package com.mnb.aea.service;

import java.time.ZoneOffset;
import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import com.mnb.aea.repository.TokenRedefinicaoRepository;

@Component
public class LimpezaDeTokensDeRedefinicao {

    private static final Logger log = LoggerFactory.getLogger(LimpezaDeTokensDeRedefinicao.class);

    private static final long DIAS_DE_RETENCAO = 7;

    private final TokenRedefinicaoRepository tokenRedefinicaoRepository;

    public LimpezaDeTokensDeRedefinicao(TokenRedefinicaoRepository tokenRedefinicaoRepository) {
        this.tokenRedefinicaoRepository = tokenRedefinicaoRepository;
    }

    // Todo dia às 06:00 UTC (03:00 em Brasília). Apagar é idempotente, então
    // não tem problema se mais de uma instância rodar ao mesmo tempo.
    @Scheduled(cron = "0 0 6 * * *", zone = "UTC")
    @Transactional
    public void apagarTokensAntigos() {
        OffsetDateTime limite = OffsetDateTime.now(ZoneOffset.UTC).minusDays(DIAS_DE_RETENCAO);
        int apagados = tokenRedefinicaoRepository.apagarVencidosAntesDe(limite);
        log.info("Limpeza de tokens de redefinição: {} registro(s) apagado(s)", apagados);
    }
}
