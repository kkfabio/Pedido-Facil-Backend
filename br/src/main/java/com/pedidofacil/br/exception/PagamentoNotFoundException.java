package com.pedidofacil.br.exception;

public class PagamentoNotFoundException extends RuntimeException {

    public PagamentoNotFoundException(Long id) {
        super("Pagamento não encontrado com id: " + id);
    }
}