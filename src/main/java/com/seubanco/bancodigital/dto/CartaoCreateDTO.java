package com.seubanco.bancodigital.dto;

import com.seubanco.bancodigital.entity.Cartao.TipoCartao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartaoCreateDTO {

    @NotNull
    private Long contaId;

    @NotNull
    private TipoCartao tipo;

    @NotBlank
    private String senha;

    // crédito
    private BigDecimal limiteCredito;

    // débito
    private BigDecimal limiteDiarioDebito;
}
