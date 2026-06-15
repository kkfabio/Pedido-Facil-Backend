package com.pedidofacil.br.repository;

import com.pedidofacil.br.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    List<ItemPedido> findAllByPedidoId(Long pedidoId);

    Optional<ItemPedido> findByIdAndPedidoId(Long id, Long pedidoId);
}