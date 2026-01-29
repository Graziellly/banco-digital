package com.seubanco.bancodigital.service;

import com.seubanco.bancodigital.dto.CartaoCreateDTO;
import com.seubanco.bancodigital.dto.CartaoPagamentoDTO;
import com.seubanco.bancodigital.dto.ValorDTO;
import com.seubanco.bancodigital.entity.Cartao;
import com.seubanco.bancodigital.entity.Conta;
import com.seubanco.bancodigital.exception.BusinessException;
import com.seubanco.bancodigital.exception.NotFoundException;
import com.seubanco.bancodigital.repository.CartaoRepository;
import com.seubanco.bancodigital.repository.ContaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartaoService {

    private final CartaoRepository cartaoRepo;
    private final ContaRepository contaRepo;

    public Cartao emitir(CartaoCreateDTO dto) {
        Conta conta = contaRepo.findById(dto.getContaId())
                .orElseThrow(() -> new NotFoundException("Conta não encontrada"));

        if (dto.getTipo() == Cartao.TipoCartao.CREDITO) {
            if (dto.getLimiteCredito() == null || dto.getLimiteCredito().compareTo(BigDecimal.ZERO) <= 0)
                throw new BusinessException("Limite de crédito obrigatório e > 0");
        } else {
            if (dto.getLimiteDiarioDebito() == null || dto.getLimiteDiarioDebito().compareTo(BigDecimal.ZERO) <= 0)
                throw new BusinessException("Limite diário do débito obrigatório e > 0");
        }

        Cartao c = Cartao.builder()
                .conta(conta)
                .tipo(dto.getTipo())
                .status(Cartao.Status.ATIVO)
                .senha(dto.getSenha())
                .numero(gerarNumero())
                .limiteCredito(dto.getLimiteCredito())
                .faturaAberta(dto.getTipo() == Cartao.TipoCartao.CREDITO ? BigDecimal.ZERO : null)
                .limiteDiarioDebito(dto.getLimiteDiarioDebito())
                .build();

        return cartaoRepo.save(c);
    }

    public Cartao obter(Long id) {
        return cartaoRepo.findById(id).orElseThrow(() -> new NotFoundException("Cartão não encontrado"));
    }

    @Transactional
    public Cartao alterarLimite(Long id, ValorDTO dto) {
        Cartao c = obter(id);
        if (c.getTipo() != Cartao.TipoCartao.CREDITO)
            throw new BusinessException("Limite é só para crédito");
        c.setLimiteCredito(dto.getValor());
        return c;
    }

    @Transactional
    public Cartao status(Long id, boolean ativo) {
        Cartao c = obter(id);
        c.setStatus(ativo ? Cartao.Status.ATIVO : Cartao.Status.INATIVO);
        return c;
    }

    @Transactional
    public Cartao trocarSenha(Long id, String novaSenha) {
        if (novaSenha == null || novaSenha.isBlank())
            throw new BusinessException("Senha inválida");
        Cartao c = obter(id);
        c.setSenha(novaSenha);
        return c;
    }

    @Transactional
    public void pagamento(Long id, CartaoPagamentoDTO dto) {
        Cartao c = obter(id);
        if (c.getStatus() != Cartao.Status.ATIVO)
            throw new BusinessException("Cartão inativo");

        BigDecimal valor = dto.getValor();
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Valor inválido");

        if (c.getTipo() == Cartao.TipoCartao.DEBITO) {
            Conta conta = c.getConta();
            if (conta.getSaldo().compareTo(valor) < 0)
                throw new BusinessException("Saldo insuficiente na conta");
            conta.setSaldo(conta.getSaldo().subtract(valor));
        } else {
            BigDecimal fatura = c.getFaturaAberta();
            BigDecimal novo = fatura.add(valor);
            if (novo.compareTo(c.getLimiteCredito()) > 0)
                throw new BusinessException("Limite de crédito excedido");
            c.setFaturaAberta(novo);
        }
    }

    public BigDecimal fatura(Long id) {
        Cartao c = obter(id);
        if (c.getTipo() != Cartao.TipoCartao.CREDITO)
            throw new BusinessException("Fatura é só para crédito");
        return c.getFaturaAberta();
    }

    @Transactional
    public void pagarFatura(Long id, ValorDTO dto) {
        Cartao c = obter(id);
        if (c.getTipo() != Cartao.TipoCartao.CREDITO)
            throw new BusinessException("Pagamento de fatura é só para crédito");

        BigDecimal valor = dto.getValor();
        if (valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Valor inválido");

        if (valor.compareTo(c.getFaturaAberta()) > 0)
            throw new BusinessException("Valor maior que a fatura");

        Conta conta = c.getConta();
        if (conta.getSaldo().compareTo(valor) < 0)
            throw new BusinessException("Saldo insuficiente na conta");

        conta.setSaldo(conta.getSaldo().subtract(valor));
        c.setFaturaAberta(c.getFaturaAberta().subtract(valor));
    }

    @Transactional
    public Cartao limiteDiario(Long id, ValorDTO dto) {
        Cartao c = obter(id);
        if (c.getTipo() != Cartao.TipoCartao.DEBITO)
            throw new BusinessException("Limite diário é só para débito");
        c.setLimiteDiarioDebito(dto.getValor());
        return c;
    }

    private String gerarNumero() {
        return "54" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }
}
