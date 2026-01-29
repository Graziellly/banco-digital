package com.seubanco.bancodigital.service;

import com.seubanco.bancodigital.dto.ClienteCreateDTO;
import com.seubanco.bancodigital.entity.Cliente;
import com.seubanco.bancodigital.exception.BusinessException;
import com.seubanco.bancodigital.exception.NotFoundException;
import com.seubanco.bancodigital.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;

    public Cliente criar(ClienteCreateDTO dto) {
        repo.findByCpf(dto.getCpf()).ifPresent(c -> {
            throw new BusinessException("CPF já cadastrado");
        });

        Cliente c = Cliente.builder()
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .build();

        return repo.save(c);
    }

    public Cliente obter(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Cliente não encontrado"));
    }

    public Cliente atualizar(Long id, ClienteCreateDTO dto) {
        Cliente c = obter(id);
        c.setNome(dto.getNome());
        c.setEmail(dto.getEmail());
        c.setTelefone(dto.getTelefone());
        return repo.save(c);
    }

    public void remover(Long id) {
        Cliente c = obter(id);
        repo.delete(c);
    }

    public List<Cliente> listar() {
        return repo.findAll();
    }
}
