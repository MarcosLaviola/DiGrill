package com.dgrill.exception;

public class EstoqueInsuficienteException extends RegraDeNegocioException {

    public EstoqueInsuficienteException(String nomeProduto, int disponivel, int solicitado) {
        super("Estoque insuficiente para \"%s\": disponível %d, solicitado %d."
                .formatted(nomeProduto, disponivel, solicitado));
    }
}
