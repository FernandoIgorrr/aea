package com.mnb.aea.infra.security;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Limitador simples por "janela fixa": cada chave (um IP, um e-mail...) pode fazer
 * no máximo N tentativas dentro de uma janela de tempo. Passou disso, é bloqueada
 * até a janela acabar.
 *
 * Fica na memória desta instância da aplicação. Se um dia você rodar várias
 * instâncias atrás de um balanceador, o limite passa a valer por instância;
 * nesse caso o ideal é mover o contador para o Redis.
 *
 * Precisa de @EnableScheduling na classe principal da aplicação (por causa da limpeza abaixo).
 */
@Component
public class LimitadorDeTentativas {

    private record Janela(Instant inicio, AtomicInteger tentativas) {
    }

    private final ConcurrentMap<String, Janela> janelas = new ConcurrentHashMap<>();

    /** Registra uma tentativa e diz se ela ainda está dentro do limite. */
    public boolean permitir(String chave, int maximo, Duration duracao) {
        Instant agora = Instant.now();

        // compute() é atômico por chave: abre uma janela nova se a anterior já acabou
        Janela janela = janelas.compute(chave, (k, atual) ->
                (atual == null || atual.inicio().plus(duracao).isBefore(agora))
                        ? new Janela(agora, new AtomicInteger(0))
                        : atual);

        return janela.tentativas().incrementAndGet() <= maximo;
    }

    // Sem isso o mapa só cresceria. As janelas usadas aqui são de no máximo 1 hora.
    @Scheduled(fixedDelay = 600_000)
    void limparJanelasAntigas() {
        Instant limite = Instant.now().minus(Duration.ofHours(2));
        janelas.entrySet().removeIf(entrada -> entrada.getValue().inicio().isBefore(limite));
    }
}
