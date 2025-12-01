package com.br.granja.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.br.granja.validation.ValidCpf;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendedorRequestDTO {
	
	@NotBlank(message = "CPF é obrigatório")
    @ValidCpf
    private String cpf;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotBlank(message = "Matrícula é obrigatória")
    @Size(max = 50, message = "Matrícula deve ter no máximo 50 caracteres")
    private String matricula;

}
