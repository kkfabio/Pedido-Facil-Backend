package com.pedidofacil.br.repository;

import com.pedidofacil.br.enums.StatusPedido;
import com.pedidofacil.br.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findAllByClienteId(Long clienteId);

    List<Pedido> findAllByStatus(StatusPedido status);
}