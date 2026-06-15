package com.pedidofacil.br.service;

import com.pedidofacil.br.dto.ItemPedidoRequest;
import com.pedidofacil.br.dto.ItemPedidoResponse;
import com.pedidofacil.br.dto.PedidoResponse;
import com.pedidofacil.br.enums.StatusPedido;
import com.pedidofacil.br.exception.ClienteNotFoundException;
import com.pedidofacil.br.exception.PedidoNotFoundException;
import com.pedidofacil.br.exception.ProdutoNotFoundException;
import com.pedidofacil.br.model.Cliente;
import com.pedidofacil.br.model.ItemPedido;
import com.pedidofacil.br.model.Pedido;
import com.pedidofacil.br.model.Produto;
import com.pedidofacil.br.repository.ClienteRepository;
import com.pedidofacil.br.repository.ItemPedidoRepository;
import com.pedidofacil.br.repository.PedidoRepository;
import com.pedidofacil.br.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public List<PedidoResponse> listarTodos() {
        log.info("Listando todos os pedidos");
        return pedidoRepository.findAll()
                .stream()
                .map(PedidoResponse::fromEntity)
                .toList();
    }

    public List<PedidoResponse> listarPorCliente(Long clienteId) {
        log.info("Listando pedidos do cliente id: {}", clienteId);
        return pedidoRepository.findAllByClienteId(clienteId)
                .stream()
                .map(PedidoResponse::fromEntity)
                .toList();
    }

    public PedidoResponse buscarPorId(Long id) {
        log.info("Buscando pedido com id: {}", id);
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNotFoundException(id));
        return PedidoResponse.fromEntity(pedido);
    }

    @Transactional
    public PedidoResponse criar(Long clienteId) {
        log.info("Criando pedido para cliente id: {}", clienteId);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNotFoundException(clienteId));

        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .status(StatusPedido.ABERTO)
                .total(BigDecimal.ZERO)
                .build();

        Pedido salvo = pedidoRepository.save(pedido);
        return PedidoResponse.fromEntity(salvo);
    }

    @Transactional
    public ItemPedidoResponse adicionarItem(Long pedidoId, ItemPedidoRequest request) {
        log.info("Adicionando item ao pedido id: {}", pedidoId);
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new IllegalStateException("Não é possível adicionar itens a um pedido com status: " + pedido.getStatus());
        }

        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new ProdutoNotFoundException(request.getProdutoId()));

        if (!produto.getAtivo()) {
            throw new IllegalArgumentException("Produto inativo não pode ser adicionado ao pedido.");
        }

        if (produto.getEstoque() < request.getQuantidade()) {
            throw new IllegalArgumentException("Estoque insuficiente. Disponível: " + produto.getEstoque());
        }

        ItemPedido item = ItemPedido.builder()
                .pedido(pedido)
                .produto(produto)
                .quantidade(request.getQuantidade())
                .precoUnitario(produto.getPreco())
                .subtotal(produto.getPreco().multiply(BigDecimal.valueOf(request.getQuantidade())))
                .build();

        itemPedidoRepository.save(item);

        recalcularTotal(pedido);

        return ItemPedidoResponse.fromEntity(item);
    }

    @Transactional
    public void removerItem(Long pedidoId, Long itemId) {
        log.info("Removendo item id: {} do pedido id: {}", itemId, pedidoId);
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new IllegalStateException("Não é possível remover itens de um pedido com status: " + pedido.getStatus());
        }

        ItemPedido item = itemPedidoRepository.findByIdAndPedidoId(itemId, pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no pedido."));

        itemPedidoRepository.delete(item);

        recalcularTotal(pedido);
    }

    @Transactional
    public PedidoResponse avancarStatus(Long id) {
        log.info("Avançando status do pedido id: {}", id);
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNotFoundException(id));

        if (pedido.getStatus() == StatusPedido.PAGO) {
            pedido.setStatus(StatusPedido.ENVIADO);
        } else {
            throw new IllegalStateException("Transição de status inválida. Status atual: " + pedido.getStatus());
        }

        Pedido atualizado = pedidoRepository.save(pedido);
        return PedidoResponse.fromEntity(atualizado);
    }

    private void recalcularTotal(Pedido pedido) {
        List<ItemPedido> itens = itemPedidoRepository.findAllByPedidoId(pedido.getId());
        BigDecimal total = itens.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        pedido.setTotal(total);
        pedidoRepository.save(pedido);
    }
}