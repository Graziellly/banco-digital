package com.seubanco.bancodigital.repository;

import com.seubanco.bancodigital.entity.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaRepository extends JpaRepository<Conta, Long> {
}
