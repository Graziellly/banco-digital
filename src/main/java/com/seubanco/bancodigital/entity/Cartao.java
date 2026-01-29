package com.seubanco.bancodigital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cartao {

    public enum TipoCartao {
        CREDITO,
        DEBITO
    }

    public enum Status {
        ATIVO,
        INATIVO
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Conta conta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCartao tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private BigDecimal limiteCredito;

    private BigDecimal faturaAberta;

    private BigDecimal limiteDiarioDebito;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false, unique = true)
    private String numero;
}
