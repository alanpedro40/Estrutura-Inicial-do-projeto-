package com.carteira.model;

import java.math.BigDecimal;

/**
 * Conta corrente: além do saldo, permite usar um limite de cheque especial.
 */
public class ContaCorrente extends Conta {

    private final BigDecimal limite;

    public ContaCorrente(String numero, Cliente titular, BigDecimal limite) {
        super(numero, titular);
        if (limite == null || limite.signum() < 0) {
            throw new IllegalArgumentException("O limite não pode ser negativo.");
        }
        this.limite = limite;
    }

    public BigDecimal getLimite() {
        return limite;
    }

    /** Saldo somado ao limite do cheque especial (sobrescrita do método da classe base). */
    @Override
    public BigDecimal getSaldoDisponivel() {
        return getSaldo().add(limite);
    }

    @Override
    public String getTipoConta() {
        return "Conta Corrente";
    }
}
