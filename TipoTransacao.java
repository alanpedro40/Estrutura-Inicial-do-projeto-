package com.carteira.model;

/**
 * Tipos de movimentação registrados no extrato.
 * Enum com descrição amigável para exibição.
 */
public enum TipoTransacao {

    DEPOSITO("Depósito"),
    SAQUE("Saque"),
    PAGAMENTO("Pagamento"),
    PIX_ENVIADO("Pix enviado"),
    PIX_RECEBIDO("Pix recebido"),
    RENDIMENTO("Rendimento"),
    COMPRA_CARTAO("Compra cartão"),
    PAGAMENTO_FATURA("Pagamento fatura");

    private final String descricao;

    TipoTransacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
