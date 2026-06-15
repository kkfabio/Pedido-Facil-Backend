package com.pedidofacil.br.controller;

import com.pedidofacil.br.dto.ItemPedidoRequest;
import com.pedidofacil.br.dto.ItemPedidoResponse;
import com.pedidofacil.br.dto.PedidoResponse;
import com.pedidofacil.br.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PedidoResponse>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(pedidoService.listarPorCliente(clienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@RequestParam Long clienteId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criar(clienteId));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<ItemPedidoResponse> adicionarItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.adicionarItem(id, request));
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public ResponseEntity<Void> removerItem(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        pedidoService.removerItem(id, itemId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PedidoResponse> avancarStatus(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.avancarStatus(id));
    }
}