package com.br.granja.api.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendedorResponseDTO {	
	private Long id;
    private String cpf;
    private String nome;
    private String matricula;
    private Instant criadoEm;
}
