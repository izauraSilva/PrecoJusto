package com.br.granja.api.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendaResponseDTO {
    private Long vendaId;
    private String cliente;
    private String vendedor;
    private List<String> patos;
    private LocalDateTime dataVenda;
}
