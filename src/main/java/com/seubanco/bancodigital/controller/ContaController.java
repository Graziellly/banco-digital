package com.seubanco.bancodigital.controller;

import com.seubanco.bancodigital.dto.ContaCreateDTO;
import com.seubanco.bancodigital.dto.TransferenciaDTO;
import com.seubanco.bancodigital.dto.ValorDTO;
import com.seubanco.bancodigital.entity.Conta;
import com.seubanco.bancodigital.service.ContaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/contas")
public class ContaController {

    private final ContaService service;

    @PostMapping
    public Conta criar(@Valid @RequestBody ContaCreateDTO dto) {
        return service.criar(dto.getClienteId(), dto.getTipo());
    }

    @GetMapping("/{id}")
    public Conta obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @GetMapping("/{id}/saldo")
    public BigDecimal saldo(@PathVariable Long id) {
        return service.saldo(id);
    }

    @PostMapping("/{id}/deposito")
    public Conta deposito(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        return service.deposito(id, dto);
    }

    @PostMapping("/{id}/saque")
    public Conta saque(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        return service.saque(id, dto);
    }

    @PostMapping("/{id}/transferencia")
    public void transferencia(@PathVariable Long id, @Valid @RequestBody TransferenciaDTO dto) {
        service.transferencia(id, dto);
    }

    @PostMapping("/{id}/pix")
    public void pix(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        service.pix(id, dto);
    }

    @PutMapping("/{id}/manutencao")
    public Conta manutencao(@PathVariable Long id) {
        return service.manutencao(id);
    }

    @PutMapping("/{id}/rendimentos")
    public Conta rendimentos(@PathVariable Long id) {
        return service.rendimentos(id);
    }
}
