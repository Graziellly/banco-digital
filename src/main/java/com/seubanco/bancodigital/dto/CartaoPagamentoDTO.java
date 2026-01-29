package com.seubanco.bancodigital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartaoPagamentoDTO {
    @NotNull
    private BigDecimal valor;

    private String descricao;
}
