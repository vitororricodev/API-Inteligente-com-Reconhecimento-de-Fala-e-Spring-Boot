package com.projeto.financeiro.repository;

import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.entity.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    boolean existsByCategoriaId(Long categoriaId);

    List<Orcamento> findByCategoriaIdAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
            Long categoriaId,
            LocalDate dataFim,
            LocalDate dataInicio);
}
