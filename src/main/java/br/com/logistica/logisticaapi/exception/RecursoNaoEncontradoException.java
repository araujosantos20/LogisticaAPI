package br.com.logistica.logisticaapi.exception;

// Tratamento de erro 404 - Not Found
public class RecursoNaoEncontradoException extends RuntimeException{
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
