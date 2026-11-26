package com.carteira.service;

import com.carteira.model.CartaoCredito;
import com.carteira.model.Cliente;
import com.carteira.model.Conta;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serviço que mantém as contas e cartões da carteira e coordena as operações entre eles.
 */
public class CarteiraService {

    private final Map<String, Conta> contas = new LinkedHashMap<>();
    private final Map<String, CartaoCredito> cartoes = new LinkedHashMap<>();
    private int sequencia = 1;

    /** Gera o próximo número de conta ou cartão, sem repetição. */
    public String proximoNumero() {
        return String.format("%06d", sequencia++);
    }

    public void abrirConta(Conta conta) {
        if (contas.containsKey(conta.getNumero())) {
            throw new IllegalArgumentException("Já existe uma conta com o número " + conta.getNumero() + ".");
        }
        contas.put(conta.getNumero(), conta);
    }

    public CartaoCredito emitirCartao(Cliente titular, BigDecimal limite) {
        CartaoCredito cartao = new CartaoCredito("CC" + proximoNumero(), titular, limite);
        cartoes.put(cartao.getNumero(), cartao);
        return cartao;
    }

    public Conta obterConta(String numero) {
        Conta conta = contas.get(numero);
        if (conta == null) {
            throw new IllegalArgumentException("Conta não encontrada: " + numero + ".");
        }
        return conta;
    }

    public CartaoCredito obterCartao(String numero) {
        CartaoCredito cartao = cartoes.get(numero);
        if (cartao == null) {
            throw new IllegalArgumentException("Cartão não encontrado: " + numero + ".");
        }
        return cartao;
    }

    public void transferirPix(String numeroOrigem, String numeroDestino, BigDecimal valor) {
        obterConta(numeroOrigem).enviarPix(obterConta(numeroDestino), valor);
    }

    public void pagarFatura(String numeroCartao, String numeroConta) {
        obterCartao(numeroCartao).pagarFatura(obterConta(numeroConta));
    }

    public Collection<Conta> listarContas() {
        return contas.values();
    }

    public BigDecimal saldoTotal() {
        return contas.values().stream()
                .map(Conta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
