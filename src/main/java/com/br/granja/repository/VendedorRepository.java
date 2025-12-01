package com.br.granja.repository;

import com.br.granja.domain.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {
	 boolean existsByCpf(String cpf);
	 boolean existsByMatricula(String matricula);
	 Optional<Vendedor> findByCpf(String cpf);
	 Optional<Vendedor> findByMatricula(String matricula);
	
}

