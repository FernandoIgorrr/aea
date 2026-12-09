package com.mnb.aea.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mnb.aea.domain.model.AnuncioStatus;
import com.mnb.aea.domain.model.Candidatura;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

  Optional<Candidatura> findById(Integer id);

  @Query("""
      SELECT c.anuncioDeVagas.id
      FROM Candidatura c
      WHERE c.candidato.usuario.id = :usuarioId
      """)
  List<UUID> findAnuncioIdsByUsuarioId(@Param("usuarioId") UUID usuarioId);

  @Query("""
      SELECT c FROM Candidatura c
      WHERE c.candidato.usuario.id = :usuarioId
        AND c.anuncioDeVagas.id = :anuncioId
      """)
  Optional<Candidatura> buscarDoUsuarioNaVaga(
      @Param("usuarioId") UUID usuarioId,
      @Param("anuncioId") UUID anuncioId);

  @Query("""
      SELECT c FROM Candidatura c
      WHERE c.anuncioDeVagas.id = :anuncioId
      """)
  List<Candidatura> findByAnuncioDeVagasId(@Param("anuncioId") UUID anuncioId);

  boolean existsByCandidatoIdAndAnuncioDeVagasId(Integer candidatoId, UUID anuncioId);

  @Query("""
      SELECT c.anuncioDeVagas.id
      FROM Candidatura c
      WHERE c.candidato.usuario.id = :usuarioId
        AND c.anuncioDeVagas.status = :status
      """)
  List<UUID> findAnuncioIdsByUsuarioIdAndAnuncioDeVagasStatus(
      @Param("usuarioId") UUID usuarioId,
      @Param("status") AnuncioStatus status);
}
