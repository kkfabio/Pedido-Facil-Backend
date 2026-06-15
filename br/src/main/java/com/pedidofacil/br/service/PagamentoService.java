package com.pedidofacil.br.service;

import com.pedidofacil.br.dto.PagamentoRequest;
import com.pedidofacil.br.dto.PagamentoResponse;
import com.pedidofacil.br.enums.StatusPedido;
import com.pedidofacil.br.enums.TipoPagamento;
import com.pedidofacil.br.exception.PagamentoNotFoundException;
import com.pedidofacil.br.exception.PedidoNotFoundException;
import com.pedidofacil.br.model.ItemPedido;
import com.pedidofacil.br.model.Pagamento;
import com.pedidofacil.br.model.Pedido;
import com.pedidofacil.br.model.Produto;
import com.pedidofacil.br.repository.ItemPedidoRepository;
import com.pedidofacil.br.repository.PagamentoRepository;
import com.pedidofacil.br.repository.PedidoRepository;
import com.pedidofacil.br.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public PagamentoResponse buscarPorPedido(Long pedidoId) {
        log.info("Buscando pagamento do pedido id: {}", pedidoId);
        Pagamento pagamento = pagamentoRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new PagamentoNotFoundException(pedidoId));
        return PagamentoResponse.fromEntity(pagamento);
    }

    @Transactional
    public PagamentoResponse registrar(Long pedidoId, PagamentoRequest request) {
        log.info("Registrando pagamento para pedido id: {}", pedidoId);

        // Busca o pedido
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        // R4 — Pedido deve estar ABERTO para receber pagamento
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new IllegalStateException("Pagamento só pode ser registrado em pedidos com status ABERTO.");
        }

        // R4 — Pedido já tem pagamento
        if (pagamentoRepository.existsByPedidoId(pedidoId)) {
            throw new IllegalStateException("Este pedido já possui um pagamento registrado.");
        }

        // R9 — Validação dos campos por tipo de pagamento
        validarCamposPorTipo(request);

        // R2 — Valor deve ser igual ao total do pedido
        if (request.getValor().compareTo(pedido.getTotal()) != 0) {
            throw new IllegalArgumentException(
                    "O valor do pagamento deve ser igual ao total do pedido: " + pedido.getTotal());
        }

        // Salva o pagamento
        Pagamento pagamento = Pagamento.builder()
                .pedido(pedido)
                .tipo(request.getTipo())
                .valor(request.getValor())
                .bandeira(request.getBandeira())
                .parcelas(request.getParcelas())
                .tipoCartao(request.getTipoCartao())
                .chavePix(request.getChavePix())
                .build();

        pagamentoRepository.save(pagamento);

        // R1 — Debita estoque dos produtos
        List<ItemPedido> itens = itemPedidoRepository.findAllByPedidoId(pedidoId);
        for (ItemPedido item : itens) {
            Produto produto = item.getProduto();
            int novoEstoque = produto.getEstoque() - item.getQuantidade();
            if (novoEstoque < 0) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para o produto: " + produto.getNome());
            }
            produto.setEstoque(novoEstoque);
            produtoRepository.save(produto);
        }

        // Avança status do pedido para PAGO
        pedido.setStatus(StatusPedido.PAGO);
        pedidoRepository.save(pedido);

        return PagamentoResponse.fromEntity(pagamento);
    }

    private void validarCamposPorTipo(PagamentoRequest request) {
        if (request.getTipo() == TipoPagamento.CARTAO) {
            if (request.getBandeira() == null || request.getBandeira().isBlank()) {
                throw new IllegalArgumentException("Bandeira é obrigatória para pagamento com cartão.");
            }
            if (request.getParcelas() == null || request.getParcelas() < 1) {
                throw new IllegalArgumentException("Parcelas é obrigatório e deve ser no mínimo 1 para pagamento com cartão.");
            }
            if (request.getTipoCartao() == null) {
                throw new IllegalArgumentException("Tipo do cartão é obrigatório para pagamento com cartão.");
            }
        } else if (request.getTipo() == TipoPagamento.PIX) {
            if (request.getChavePix() == null || request.getChavePix().isBlank()) {
                throw new IllegalArgumentException("Chave PIX é obrigatória para pagamento com PIX.");
            }
        }
    }
}