package br.com.transacoes.shared;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
