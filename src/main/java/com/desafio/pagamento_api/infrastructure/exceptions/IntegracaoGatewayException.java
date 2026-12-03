package com.desafio.pagamento_api.infrastructure.exceptions;

public class IntegracaoGatewayException extends RuntimeException {
    public IntegracaoGatewayException(String mensagem) {
        super(mensagem);
    }

    public IntegracaoGatewayException(String mensagem, Throwable throwable) {
        super(mensagem, throwable);
    }
}
