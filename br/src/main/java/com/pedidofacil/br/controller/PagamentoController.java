package com.pedidofacil.br.controller;

import com.pedidofacil.br.dto.PagamentoRequest;
import com.pedidofacil.br.dto.PagamentoResponse;
import com.pedidofacil.br.service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @GetMapping("/{pedidoId}/pagamentos")
    public ResponseEntity<PagamentoResponse> buscarPorPedido(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(pagamentoService.buscarPorPedido(pedidoId));
    }

    @PostMapping("/{pedidoId}/pagamentos")
    public ResponseEntity<PagamentoResponse> registrar(
            @PathVariable Long pedidoId,
            @Valid @RequestBody PagamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.registrar(pedidoId, request));
    }
}