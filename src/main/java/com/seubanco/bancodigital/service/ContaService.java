package com.seubanco.bancodigital.service;

import com.seubanco.bancodigital.dto.TransferenciaDTO;
import com.seubanco.bancodigital.dto.ValorDTO;
import com.seubanco.bancodigital.entity.Cliente;
import com.seubanco.bancodigital.entity.Conta;
import com.seubanco.bancodigital.exception.BusinessException;
import com.seubanco.bancodigital.exception.NotFoundException;
import com.seubanco.bancodigital.repository.ClienteRepository;
import com.seubanco.bancodigital.repository.ContaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContaService {

    private final ContaRepository contaRepo;
    private final ClienteRepository clienteRepo;

    public Conta criar(Long clienteId, Conta.TipoConta tipo) {
        Cliente cliente = clienteRepo.findById(clienteId)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));

        Conta conta = Conta.builder()
                .cliente(cliente)
                .tipo(tipo)
                .saldo(BigDecimal.ZERO)
                .numero(gerarNumero())
                .build();

        return contaRepo.save(conta);
    }

    public Conta obter(Long id) {
        return contaRepo.findById(id).orElseThrow(() -> new NotFoundException("Conta não encontrada"));
    }

    public BigDecimal saldo(Long id) {
        return obter(id).getSaldo();
    }

    @Transactional
    public Conta deposito(Long id, ValorDTO dto) {
        Conta c = obter(id);
        c.setSaldo(c.getSaldo().add(dto.getValor()));
        return c;
    }

    @Transactional
    public Conta saque(Long id, ValorDTO dto) {
        Conta c = obter(id);
        if (c.getSaldo().compareTo(dto.getValor()) < 0) throw new BusinessException("Saldo insuficiente");
        c.setSaldo(c.getSaldo().subtract(dto.getValor()));
        return c;
    }

    @Transactional
    public void transferencia(Long idOrigem, TransferenciaDTO dto) {
        if (idOrigem.equals(dto.getContaDestinoId()))
            throw new BusinessException("Conta destino inválida");

        Conta origem = obter(idOrigem);
        Conta destino = obter(dto.getContaDestinoId());

        BigDecimal valor = dto.getValor();
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Valor inválido");

        if (origem.getSaldo().compareTo(valor) < 0)
            throw new BusinessException("Saldo insuficiente");

        origem.setSaldo(origem.getSaldo().subtract(valor));
        destino.setSaldo(destino.getSaldo().add(valor));
    }

    @Transactional
    public void pix(Long id, ValorDTO dto) {
        // Pix simplificado: apenas debita da conta
        saque(id, dto);
    }

    @Transactional
    public Conta manutencao(Long id) {
        Conta c = obter(id);
        if (c.getTipo() != Conta.TipoConta.CORRENTE)
            throw new BusinessException("Taxa de manutenção só para conta corrente");

        BigDecimal taxa = new BigDecimal("12.90");
        if (c.getSaldo().compareTo(taxa) < 0)
            throw new BusinessException("Saldo insuficiente para taxa");

        c.setSaldo(c.getSaldo().subtract(taxa));
        return c;
    }

    @Transactional
    public Conta rendimentos(Long id) {
        Conta c = obter(id);
        if (c.getTipo() != Conta.TipoConta.POUPANCA)
            throw new BusinessException("Rendimentos só para poupança");

        BigDecimal rendimento = c.getSaldo().multiply(new BigDecimal("0.005")); // 0,5% exemplo
        c.setSaldo(c.getSaldo().add(rendimento));
        return c;
    }

    private String gerarNumero() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }
}
