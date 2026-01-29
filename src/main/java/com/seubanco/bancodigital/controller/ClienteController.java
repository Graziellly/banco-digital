package com.seubanco.bancodigital.controller;

import com.seubanco.bancodigital.dto.ClienteCreateDTO;
import com.seubanco.bancodigital.entity.Cliente;
import com.seubanco.bancodigital.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    @PostMapping
    public Cliente criar(@Valid @RequestBody ClienteCreateDTO dto) {
        return service.criar(dto);
    }

    @GetMapping("/{id}")
    public Cliente obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody ClienteCreateDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }

    @GetMapping
    public List<Cliente> listar() {
        return service.listar();
    }
}
