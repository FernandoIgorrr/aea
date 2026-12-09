package com.mnb.aea.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anuncio_id", nullable = false)
    private AnuncioDeVagas anuncioDeVagas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidato_id", nullable = false)
    private Candidato candidato;

    @Column(nullable = false, length = 500)
    private String curriculoChave;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime criadoEm;


   @PrePersist
    protected void onCreate() {
        this.criadoEm = OffsetDateTime.now();
    }

    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}