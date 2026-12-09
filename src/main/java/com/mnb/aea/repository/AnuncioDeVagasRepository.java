package com.mnb.aea.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mnb.aea.domain.model.AnuncioDeVagas;
import com.mnb.aea.domain.model.AnuncioStatus;

public interface AnuncioDeVagasRepository extends JpaRepository<AnuncioDeVagas, UUID> {
        @Query("""
                        SELECT a FROM AnuncioDeVagas a
                        WHERE a.status = AnuncioStatus.ATIVO
                            AND (CAST(:keyword AS string) IS NULL OR LOWER(a.titulo) LIKE LOWER(concat('%', CAST(:keyword AS string), '%')))
                            AND (CAST(:city AS string) IS NULL OR a.cidade.nome = CAST(:city AS string))
                            AND (CAST(:contractType AS string) IS NULL OR a.tipoDeContrato.nome = CAST(:contractType AS string))
                        """)
        List<AnuncioDeVagas> buscar(
                        @Param("keyword") String keyword,
                        @Param("city") String city,
                        @Param("contractType") String contractType);

        @Query("""
                        SELECT a FROM AnuncioDeVagas a
                        WHERE a.status = :status
                        """)
        List<AnuncioDeVagas> listarVagasPorStatus(@Param("status") AnuncioStatus status);

}