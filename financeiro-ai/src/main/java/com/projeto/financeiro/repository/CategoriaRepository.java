package com.projeto.financeiro.repository;

import java.util.Optional;

import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNomeIgnoreCaseAndTipo(String nome, TipoTransacao tipo);

    boolean existsByNomeIgnoreCaseAndTipo(String nome, TipoTransacao tipo);
}
