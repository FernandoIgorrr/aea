package com.mnb.aea.repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mnb.aea.domain.model.TokenRedefinicao;

public interface TokenRedefinicaoRepository extends JpaRepository<TokenRedefinicao, UUID> {
    Optional<TokenRedefinicao> findByTokenHash(String tokenHash);

    // usado pela página do front para saber se o link ainda vale (não consome o
    // link)
    boolean existsByTokenHashAndUsadoEmIsNullAndExpiraEmAfter(String tokenHash, OffsetDateTime agora);

    /**
     * Consome o link. É UM único UPDATE que confere tudo ao mesmo tempo:
     * o token existe, ainda não foi usado e não expirou. Devolve 1 se conseguiu
     * e 0 se não. Por ser uma única instrução no banco, dois cliques ao mesmo
     * tempo no mesmo link nunca passam os dois.
     */
    @Modifying
    @Query("""
            UPDATE TokenRedefinicao t
            SET t.usadoEm = :agora
            WHERE t.tokenHash = :tokenHash
              AND t.usadoEm IS NULL
              AND t.expiraEm > :agora
            """)
    int marcarComoUsado(@Param("tokenHash") String tokenHash, @Param("agora") OffsetDateTime agora);

    // quando a pessoa pede um link novo, os anteriores ainda não usados deixam de
    // valer
    @Modifying
    @Query("""
            UPDATE TokenRedefinicao t
            SET t.usadoEm = :agora
            WHERE t.usuario.id = :usuarioId
              AND t.usadoEm IS NULL
            """)
    void invalidarPendentes(@Param("usuarioId") UUID usuarioId, @Param("agora") OffsetDateTime agora);

    @Modifying
    @Query("DELETE FROM TokenRedefinicaoSenha t WHERE t.expiraEm < :limite")
    int apagarVencidosAntesDe(@Param("limite") OffsetDateTime limite);
}
