package com.pedidofacil.br.repository;

import com.pedidofacil.br.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAllByAtivoTrue();

    boolean existsByNomeIgnoreCase(String nome);
}