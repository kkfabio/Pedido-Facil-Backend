package com.pedidofacil.br.model;

import com.pedidofacil.br.enums.TipoCartao;
import com.pedidofacil.br.enums.TipoPagamento;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPagamento tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    // Campos exclusivos de CARTAO
    @Column(nullable = true)
    private String bandeira;

    @Column(nullable = true)
    private Integer parcelas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private TipoCartao tipoCartao;

    // Campo exclusivo de PIX
    @Column(nullable = true)
    private String chavePix;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    private void prePersist() {
        this.criadoEm = LocalDateTime.now();
    }
}