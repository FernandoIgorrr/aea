package com.mnb.aea.domain.model;

import java.time.OffsetDateTime;

import com.mnb.aea.domain.usuario.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "log_admin_action")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LogAminAction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "log_desativacao_id_seq_gen")
    @SequenceGenerator(name = "log_desativacao_id_seq_gen", sequenceName = "log_desativacao_id_seq", allocationSize = 1)
    private Integer id;

    // usuário que foi desativado/reativado
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // admin que executou a ação (extraído do token)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private Usuario admin;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminAction action;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;
}