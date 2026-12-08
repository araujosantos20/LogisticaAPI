package br.com.logistica.logisticaapi.exception;

// Tratamento de erro 409 - Conflict
public class ConflitoException  extends RuntimeException{
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
