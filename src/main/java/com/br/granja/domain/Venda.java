package com.br.granja.domain;

import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "venda")
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    private Vendedor vendedor;

    @ManyToMany
    @JoinTable(
        name = "venda_patos",
        joinColumns = @JoinColumn(name = "venda_id"),
        inverseJoinColumns = @JoinColumn(name = "pato_id")
    )
    private List<Pato> patos;

    private Double valorTotal;

    @Column(nullable = false)
    private LocalDateTime dataVenda;
}

