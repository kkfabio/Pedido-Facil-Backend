package com.pedidofacil.br.dto;

import com.pedidofacil.br.enums.StatusPedido;
import com.pedidofacil.br.model.Pedido;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoResponse {

    private Long id;
    private Long clienteId;
    private String clienteNome;
    private StatusPedido status;
    private BigDecimal total;
    private List<ItemPedidoResponse> itens;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public static PedidoResponse fromEntity(Pedido pedido) {
        return PedidoResponse.builder()
                .id(pedido.getId())
                .clienteId(pedido.getCliente().getId())
                .clienteNome(pedido.getCliente().getNome())
                .status(pedido.getStatus())
                .total(pedido.getTotal())
                .itens(pedido.getItens().stream()
                        .map(ItemPedidoResponse::fromEntity)
                        .toList())
                .criadoEm(pedido.getCriadoEm())
                .atualizadoEm(pedido.getAtualizadoEm())
                .build();
    }
}