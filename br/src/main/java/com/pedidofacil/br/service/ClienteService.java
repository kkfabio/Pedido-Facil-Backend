package com.pedidofacil.br.service;

import com.pedidofacil.br.dto.ClienteRequest;
import com.pedidofacil.br.dto.ClienteResponse;
import com.pedidofacil.br.enums.Role;
import com.pedidofacil.br.exception.ClienteNotFoundException;
import com.pedidofacil.br.model.Cliente;
import com.pedidofacil.br.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public List<ClienteResponse> listarTodos() {
        log.info("Listando todos os clientes");
        return clienteRepository.findAll()
                .stream()
                .map(ClienteResponse::fromEntity)
                .toList();
    }

    public ClienteResponse buscarPorId(Long id) {
        log.info("Buscando cliente com id: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
        return ClienteResponse.fromEntity(cliente);
    }

    public ClienteResponse criar(ClienteRequest request) {
        log.info("Criando cliente com email: {}", request.getEmail());
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Já existe um cliente com esse email.");
        }

        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .senhaHash(passwordEncoder.encode(request.getSenha()))
                .role(Role.CLIENTE)
                .build();

        Cliente salvo = clienteRepository.save(cliente);
        return ClienteResponse.fromEntity(salvo);
    }

    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        log.info("Atualizando cliente com id: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));

        if (!cliente.getEmail().equalsIgnoreCase(request.getEmail())
                && clienteRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Já existe um cliente com esse email.");
        }

        cliente.setNome(request.getNome());
        cliente.setEmail(request.getEmail());
        cliente.setSenhaHash(passwordEncoder.encode(request.getSenha()));

        Cliente atualizado = clienteRepository.save(cliente);
        return ClienteResponse.fromEntity(atualizado);
    }

    public void deletar(Long id) {
        log.info("Deletando cliente com id: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
        clienteRepository.delete(cliente);
    }
}