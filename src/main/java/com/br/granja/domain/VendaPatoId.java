package com.br.granja.domain;

import java.io.Serializable;

import javax.persistence.Embeddable;

@Embeddable
public class VendaPatoId implements Serializable {	
	private static final long serialVersionUID = 1L;
	private Long vendaId;
    private Long patoId;
}
