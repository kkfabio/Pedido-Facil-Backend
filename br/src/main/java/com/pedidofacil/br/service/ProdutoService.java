package com.pedidofacil.br.service;

import com.pedidofacil.br.dto.ProdutoRequest;
import com.pedidofacil.br.dto.ProdutoResponse;
import com.pedidofacil.br.exception.ProdutoNotFoundException;
import com.pedidofacil.br.model.Produto;
import com.pedidofacil.br.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public List<ProdutoResponse> listarAtivos() {
        log.info("Listando produtos ativos");
        return produtoRepository.findAllByAtivoTrue()
                .stream()
                .map(ProdutoResponse::fromEntity)
                .toList();
    }

    public List<ProdutoResponse> listarTodos() {
        log.info("Listando todos os produtos");
        return produtoRepository.findAll()
                .stream()
                .map(ProdutoResponse::fromEntity)
                .toList();
    }

    public ProdutoResponse buscarPorId(Long id) {
        log.info("Buscando produto com id: {}", id);
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNotFoundException(id));
        return ProdutoResponse.fromEntity(produto);
    }

    public ProdutoResponse criar(ProdutoRequest request) {
        log.info("Criando produto com nome: {}", request.getNome());
        if (produtoRepository.existsByNomeIgnoreCase(request.getNome())) {
            throw new IllegalArgumentException("Já existe um produto com esse nome.");
        }

        Produto produto = Produto.builder()
                .nome(request.getNome())
                .descricao(request.getDescricao())
                .preco(request.getPreco())
                .estoque(request.getEstoque())
                .ativo(true)
                .build();

        Produto salvo = produtoRepository.save(produto);
        return ProdutoResponse.fromEntity(salvo);
    }

    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        log.info("Atualizando produto com id: {}", id);
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNotFoundException(id));

        if (!produto.getNome().equalsIgnoreCase(request.getNome())
                && produtoRepository.existsByNomeIgnoreCase(request.getNome())) {
            throw new IllegalArgumentException("Já existe um produto com esse nome.");
        }

        produto.setNome(request.getNome());
        produto.setDescricao(request.getDescricao());
        produto.setPreco(request.getPreco());
        produto.setEstoque(request.getEstoque());

        Produto atualizado = produtoRepository.save(produto);
        return ProdutoResponse.fromEntity(atualizado);
    }

    public void desativar(Long id) {
        log.info("Desativando produto com id: {}", id);
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNotFoundException(id));

        if (!produto.getAtivo()) {
            throw new IllegalStateException("Produto já está inativo.");
        }

        produto.setAtivo(false);
        produtoRepository.save(produto);
    }

    public ProdutoResponse reativar(Long id) {
        log.info("Reativando produto com id: {}", id);
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNotFoundException(id));

        if (produto.getAtivo()) {
            throw new IllegalStateException("Produto já está ativo.");
        }

        produto.setAtivo(true);
        Produto reativado = produtoRepository.save(produto);
        return ProdutoResponse.fromEntity(reativado);
    }
}