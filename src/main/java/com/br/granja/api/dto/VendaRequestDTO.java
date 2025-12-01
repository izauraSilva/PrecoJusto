package com.br.granja.api.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendaRequestDTO {
    private Long clienteId;
    private Long vendedorId;
    private List<Long> patosIds;
}