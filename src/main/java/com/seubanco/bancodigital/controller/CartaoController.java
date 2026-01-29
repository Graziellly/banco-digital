package com.seubanco.bancodigital.controller;

import com.seubanco.bancodigital.dto.CartaoCreateDTO;
import com.seubanco.bancodigital.dto.CartaoPagamentoDTO;
import com.seubanco.bancodigital.dto.ValorDTO;
import com.seubanco.bancodigital.entity.Cartao;
import com.seubanco.bancodigital.service.CartaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cartoes")
public class CartaoController {

    private final CartaoService service;

    @PostMapping
    public Cartao emitir(@Valid @RequestBody CartaoCreateDTO dto) {
        return service.emitir(dto);
    }

    @GetMapping("/{id}")
    public Cartao obter(@PathVariable Long id) {
        return service.obter(id);
    }

    @PostMapping("/{id}/pagamento")
    public void pagamento(@PathVariable Long id, @Valid @RequestBody CartaoPagamentoDTO dto) {
        service.pagamento(id, dto);
    }

    @PutMapping("/{id}/limite")
    public Cartao limite(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        return service.alterarLimite(id, dto);
    }

    @PutMapping("/{id}/status")
    public Cartao status(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean ativo = body.getOrDefault("ativo", true);
        return service.status(id, ativo);
    }

    @PutMapping("/{id}/senha")
    public Cartao senha(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.trocarSenha(id, body.get("senha"));
    }

    @GetMapping("/{id}/fatura")
    public BigDecimal fatura(@PathVariable Long id) {
        return service.fatura(id);
    }

    @PostMapping("/{id}/fatura/pagamento")
    public void pagarFatura(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        service.pagarFatura(id, dto);
    }

    @PutMapping("/{id}/limite-diario")
    public Cartao limiteDiario(@PathVariable Long id, @Valid @RequestBody ValorDTO dto) {
        return service.limiteDiario(id, dto);
    }
}
