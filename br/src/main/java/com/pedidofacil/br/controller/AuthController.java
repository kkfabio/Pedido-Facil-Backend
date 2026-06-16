package com.pedidofacil.br.controller;

import com.pedidofacil.br.dto.AuthRequest;
import com.pedidofacil.br.dto.AuthResponse;
import com.pedidofacil.br.dto.ClienteRequest;
import com.pedidofacil.br.dto.ClienteResponse;
import com.pedidofacil.br.model.Cliente;
import com.pedidofacil.br.repository.ClienteRepository;
import com.pedidofacil.br.security.JwtUtil;
import com.pedidofacil.br.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final ClienteService clienteService;
    private final ClienteRepository clienteRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        Cliente cliente = clienteRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String token = jwtUtil.gerarToken(cliente.getEmail(), cliente.getRole().name());

        return ResponseEntity.ok(AuthResponse.builder()
                .token(token)
                .email(cliente.getEmail())
                .role(cliente.getRole().name())
                .build());
    }

    @PostMapping("/register")
    public ResponseEntity<ClienteResponse> register(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(request));
    }
}