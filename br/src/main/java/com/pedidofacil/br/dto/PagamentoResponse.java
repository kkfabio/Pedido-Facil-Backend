package com.pedidofacil.br.dto;

import com.pedidofacil.br.enums.TipoCartao;
import com.pedidofacil.br.enums.TipoPagamento;
import com.pedidofacil.br.model.Pagamento;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagamentoResponse {

    private Long id;
    private Long pedidoId;
    private TipoPagamento tipo;
    private BigDecimal valor;
    private String bandeira;
    private Integer parcelas;
    private TipoCartao tipoCartao;
    private String chavePix;
    private LocalDateTime criadoEm;

    public static PagamentoResponse fromEntity(Pagamento pagamento) {
        return PagamentoResponse.builder()
                .id(pagamento.getId())
                .pedidoId(pagamento.getPedido().getId())
                .tipo(pagamento.getTipo())
                .valor(pagamento.getValor())
                .bandeira(pagamento.getBandeira())
                .parcelas(pagamento.getParcelas())
                .tipoCartao(pagamento.getTipoCartao())
                .chavePix(pagamento.getChavePix())
                .criadoEm(pagamento.getCriadoEm())
                .build();
    }
}