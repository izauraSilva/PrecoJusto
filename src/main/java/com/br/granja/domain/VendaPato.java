package com.br.granja.domain;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "venda_patos")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendaPato {

    @EmbeddedId
    private VendaPatoId id;

    @ManyToOne
    @MapsId("vendaId")
    @JoinColumn(name = "venda_id")
    private Venda venda;

    @ManyToOne
    @MapsId("patoId")
    @JoinColumn(name = "pato_id")
    private Pato pato;
}

