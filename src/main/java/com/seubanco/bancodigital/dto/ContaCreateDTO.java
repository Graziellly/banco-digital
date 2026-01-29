package com.seubanco.bancodigital.dto;

import com.seubanco.bancodigital.entity.Conta.TipoConta;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContaCreateDTO {
    @NotNull
    private Long clienteId;

    @NotNull
    private TipoConta tipo;
}
