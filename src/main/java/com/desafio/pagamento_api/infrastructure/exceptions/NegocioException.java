package com.desafio.pagamento_api.infrastructure.exceptions;

public class NegocioException extends RuntimeException {
    public NegocioException(String mensagem) {
        super(mensagem);
    }

    public NegocioException(String mensagem, Throwable throwable) {
        super(mensagem, throwable);
    }
}
