package com.br.granja.api.dto;

import java.util.List;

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
public class PatoResponseDTO {
	private Long id;
    private String nome;
    private Long maeId;
    private List<PatoResponseDTO> filhos;
}
