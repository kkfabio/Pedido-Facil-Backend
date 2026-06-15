package com.pedidofacil.br.dto;

import com.pedidofacil.br.enums.TipoCartao;
import com.pedidofacil.br.enums.TipoPagamento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagamentoRequest {

    @NotNull(message = "O tipo de pagamento é obrigatório")
    private TipoPagamento tipo;

    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que 0")
    private BigDecimal valor;

    // Campos de CARTAO
    private String bandeira;
    private Integer parcelas;
    private TipoCartao tipoCartao;

    // Campo de PIX
    private String chavePix;
}