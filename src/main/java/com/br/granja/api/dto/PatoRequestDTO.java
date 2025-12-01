package com.br.granja.api.dto;

import java.util.List;

import javax.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatoRequestDTO {

	@NotBlank(message = "Nome do pato é obrigatório")
    private String nome;
	
    private List<PatoRequestDTO> filhos;
}
