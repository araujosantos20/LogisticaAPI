package br.com.logistica.logisticaapi.exception;

public class EstoqueInsuficienteException extends RuntimeException{
    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
