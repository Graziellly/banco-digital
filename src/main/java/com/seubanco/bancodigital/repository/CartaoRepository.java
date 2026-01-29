package com.seubanco.bancodigital.repository;

import com.seubanco.bancodigital.entity.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartaoRepository extends JpaRepository<Cartao, Long> {
}
