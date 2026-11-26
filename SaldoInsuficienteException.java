package com.carteira.model;

/**
 * Lançada quando uma operação excede o saldo disponível (ou o limite do cartão).
 */
public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
