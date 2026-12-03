package com.carteira.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ContaRendimento extends Conta {

    private final BigDecimal taxaMensal;

    public ContaRendimento(String numero, Cliente titular, BigDecimal taxaMensal) {
        super(numero, titular);

        if (taxaMensal == null || taxaMensal.signum() < 0) {
            throw new IllegalArgumentException("Taxa inválida.");
        }

        this.taxaMensal = taxaMensal;
    }

    public BigDecimal getTaxaMensal() {
        return taxaMensal;
    }

    public BigDecimal aplicarRendimento() {
        BigDecimal rendimento = getSaldo()
                .multiply(taxaMensal)
                .setScale(2, RoundingMode.HALF_UP);

        if (rendimento.signum() > 0) {
            creditar(
                rendimento,
                TipoTransacao.RENDIMENTO,
                "Rendimento mensal aplicado"
            );
        }

        return rendimento;
    }

    @Override
    public String getTipoConta() {
        return "Conta Rendimento";
    }
}
