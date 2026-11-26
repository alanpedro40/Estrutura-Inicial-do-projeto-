package com.carteira.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cartão de crédito vinculado a um titular. A fatura acumula as compras
 * até ser paga a partir de uma conta.
 */
public class CartaoCredito {

    private final String numero;
    private final Cliente titular;
    private final BigDecimal limite;
    private BigDecimal fatura = BigDecimal.ZERO;
    private final List<Transacao> historico = new ArrayList<>();

    public CartaoCredito(String numero, Cliente titular, BigDecimal limite) {
        if (limite == null || limite.signum() <= 0) {
            throw new IllegalArgumentException("O limite deve ser maior que zero.");
        }
        this.numero = numero;
        this.titular = titular;
        this.limite = limite;
    }

    public String getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public BigDecimal getFatura() {
        return fatura;
    }

    public BigDecimal getLimiteDisponivel() {
        return limite.subtract(fatura);
    }

    public List<Transacao> getHistorico() {
        return Collections.unmodifiableList(historico);
    }

    public void comprar(BigDecimal valor, String descricao) {
        validarValor(valor);
        if (valor.compareTo(getLimiteDisponivel()) > 0) {
            throw new SaldoInsuficienteException("Limite insuficiente no cartão " + numero + ".");
        }
        fatura = fatura.add(valor);
        historico.add(new Transacao(TipoTransacao.COMPRA_CARTAO, valor, descricao));
    }

    /** Paga a fatura inteira debitando da conta informada. */
    public void pagarFatura(Conta contaPagadora) {
        if (fatura.signum() == 0) {
            throw new IllegalArgumentException("Não há fatura em aberto.");
        }
        contaPagadora.pagar(fatura, "Fatura cartão " + numero);
        historico.add(new Transacao(TipoTransacao.PAGAMENTO_FATURA, fatura, "Fatura paga"));
        fatura = BigDecimal.ZERO;
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }
}
