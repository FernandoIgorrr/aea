package com.mnb.aea.domain.usuario;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "outbox_usuario")
public class OutboxUsuario {

    // id sequencial: é por ele que o relay ordena (sem createdAt, de propósito)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // id do usuário a quem o evento pertence
    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 50)
    private OutboxUsuarioEventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutboxUsuarioStatus status = OutboxUsuarioStatus.PENDENTE;

    // Para quem o e-mail vai. O consumidor de e-mail não tem acesso ao banco desta
    // aplicação, então o endereço precisa viajar dentro do próprio evento.
    @Column(length = 255)
    private String email;

    // Os dois abaixo são anuláveis de propósito: depois de publicar, o relay deve
    // limpá-los para o token não ficar guardado no banco.
    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    /* @Column(length = 100)
    private String token; */
}