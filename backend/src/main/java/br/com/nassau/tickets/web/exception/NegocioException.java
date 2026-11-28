package br.com.nassau.tickets.web.exception;

import org.springframework.http.HttpStatus;

/** Violação de regra de negócio, convertida em resposta HTTP com o status informado. */
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static NegocioException naoEncontrado(String mensagem) {
        return new NegocioException(HttpStatus.NOT_FOUND, mensagem);
    }

    public static NegocioException conflito(String mensagem) {
        return new NegocioException(HttpStatus.CONFLICT, mensagem);
    }

    public static NegocioException invalido(String mensagem) {
        return new NegocioException(HttpStatus.UNPROCESSABLE_ENTITY, mensagem);
    }
}
