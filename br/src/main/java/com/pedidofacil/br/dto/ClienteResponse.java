package com.pedidofacil.br.dto;

import com.pedidofacil.br.enums.Role;
import com.pedidofacil.br.model.Cliente;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {

    private Long id;
    private String nome;
    private String email;
    private Role role;
    private LocalDateTime criadoEm;

    public static ClienteResponse fromEntity(Cliente cliente) {
        return ClienteResponse.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .email(cliente.getEmail())
                .role(cliente.getRole())
                .criadoEm(cliente.getCriadoEm())
                .build();
    }
}