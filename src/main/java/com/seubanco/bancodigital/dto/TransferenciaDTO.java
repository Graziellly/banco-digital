package com.seubanco.bancodigital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferenciaDTO {
    @NotNull
    private Long contaDestinoId;

    @NotNull
    private BigDecimal valor;
}
