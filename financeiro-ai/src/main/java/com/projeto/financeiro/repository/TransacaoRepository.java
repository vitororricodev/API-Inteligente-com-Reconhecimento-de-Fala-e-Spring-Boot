package com.projeto.financeiro.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.entity.Transacao;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    boolean existsByCategoriaId(Long categoriaId);

    @Query("""
            select t from Transacao t
            where (:tipo is null or t.tipo = :tipo)
              and (:inicio is null or t.data >= :inicio)
              and (:fim is null or t.data <= :fim)
              and (:categoriaId is null or t.categoria.id = :categoriaId)
            order by t.data desc, t.id desc
            """)
    List<Transacao> buscar(
            @Param("tipo") TipoTransacao tipo,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("categoriaId") Long categoriaId);

    @Query("""
            select coalesce(sum(t.valor), 0)
            from Transacao t
            where t.tipo = :tipo
              and t.data between :inicio and :fim
            """)
    BigDecimal somarPorTipoEPeriodo(
            @Param("tipo") TipoTransacao tipo,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("""
            select coalesce(sum(t.valor), 0)
            from Transacao t
            where t.tipo = :tipo
              and t.categoria.id = :categoriaId
              and t.data between :inicio and :fim
            """)
    BigDecimal somarPorTipoCategoriaEPeriodo(
            @Param("tipo") TipoTransacao tipo,
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("""
            select coalesce(sum(t.valor), 0)
            from Transacao t
            where t.tipo = :tipo
              and t.categoria.id = :categoriaId
            """)
    BigDecimal somarPorTipoECategoria(
            @Param("tipo") TipoTransacao tipo,
            @Param("categoriaId") Long categoriaId);

    List<Transacao> findByTipoAndDataBetweenOrderByValorDesc(
            TipoTransacao tipo,
            LocalDate inicio,
            LocalDate fim,
            Pageable pageable);

    List<Transacao> findByTipoOrderByValorDesc(TipoTransacao tipo, Pageable pageable);
}
