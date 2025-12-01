package com.br.granja.exception;

public class MaeNaoEncontradaException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MaeNaoEncontradaException() {
        super("Mãe não encontrada.");
    }

    public MaeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
