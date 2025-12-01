package com.br.granja.repository;

import com.br.granja.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByNomeIgnoreCase(String nome);

    List<Cliente> findByElegivelDesconto(boolean elegivelDesconto);
}
