package com.mnb.aea.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class AnuncioDeVagas {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descricao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empregador_id", nullable = false)
    private Empregador empregador;

    private Short quantidadeDeVagas;

    @Column(nullable = true)
    private Double salario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_de_contrato_id", nullable = false)
    private TipoDeContrato tipoDeContrato;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cidade_id", nullable = false)
    private Cidade cidade;

    @Column(nullable = false)
    private Boolean remoto;

    @Column(nullable = false)
    private OffsetDateTime publicadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 7)
    private AnuncioStatus status;

}
