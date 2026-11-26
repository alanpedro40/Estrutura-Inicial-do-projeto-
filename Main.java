package com.carteira.app;

import com.carteira.model.CartaoCredito;
import com.carteira.model.Cliente;
import com.carteira.model.Conta;
import com.carteira.model.ContaCorrente;
import com.carteira.model.ContaRendimento;
import com.carteira.model.SaldoInsuficienteException;
import com.carteira.service.CarteiraService;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Ponto de entrada da Nucarteira: menu de texto no terminal.
 */
public class Main {

    private static final Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final CarteiraService carteira = new CarteiraService();

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("=== Nucarteira ===");
        boolean ativo = true;
        while (ativo) {
            exibirMenu();
            String opcao = perguntar("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case "1" -> criarContaCorrente();
                    case "2" -> criarContaRendimento();
                    case "3" -> depositar();
                    case "4" -> sacar();
                    case "5" -> pix();
                    case "6" -> extrato();
                    case "7" -> aplicarRendimento();
                    case "8" -> emitirCartao();
                    case "9" -> comprarCartao();
                    case "10" -> pagarFatura();
                    case "0" -> ativo = false;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SaldoInsuficienteException e) {
                System.out.println("Operação recusada: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Até logo!");
    }

    private static void exibirMenu() {
        System.out.println("1 - Criar conta corrente");
        System.out.println("2 - Criar conta rendimento");
        System.out.println("3 - Depositar");
        System.out.println("4 - Sacar");
        System.out.println("5 - Enviar Pix");
        System.out.println("6 - Ver extrato");
        System.out.println("7 - Aplicar rendimento");
        System.out.println("8 - Emitir cartão de crédito");
        System.out.println("9 - Comprar no cartão");
        System.out.println("10 - Pagar fatura do cartão");
        System.out.println("0 - Sair");
    }

    private static void criarContaCorrente() {
        Cliente titular = lerCliente();
        BigDecimal limite = lerValor("Limite do cheque especial (R$): ", true);
        Conta conta = new ContaCorrente(carteira.proximoNumero(), titular, limite);
        carteira.abrirConta(conta);
        System.out.println("Conta criada: " + conta);
    }

    private static void criarContaRendimento() {
        Cliente titular = lerCliente();
        BigDecimal taxa = lerValor("Taxa mensal (ex.: 0.01 para 1%): ", true);
        Conta conta = new ContaRendimento(carteira.proximoNumero(), titular, taxa);
        carteira.abrirConta(conta);
        System.out.println("Conta criada: " + conta);
    }

    private static void depositar() {
        Conta conta = carteira.obterConta(perguntar("Número da conta: "));
        conta.depositar(lerValor("Valor (R$): ", false));
        System.out.println("Saldo atual: R$ " + conta.getSaldo());
    }

    private static void sacar() {
        Conta conta = carteira.obterConta(perguntar("Número da conta: "));
        conta.sacar(lerValor("Valor (R$): ", false));
        System.out.println("Saldo atual: R$ " + conta.getSaldo());
    }

    private static void pix() {
        String origem = perguntar("Conta de origem: ");
        String destino = perguntar("Conta de destino: ");
        carteira.transferirPix(origem, destino, lerValor("Valor (R$): ", false));
        System.out.println("Pix enviado. Saldo atual: R$ " + carteira.obterConta(origem).getSaldo());
    }

    private static void extrato() {
        Conta conta = carteira.obterConta(perguntar("Número da conta: "));
        System.out.println("Extrato de " + conta);
        if (conta.getHistorico().isEmpty()) {
            System.out.println("(sem movimentações)");
        }
        conta.getHistorico().forEach(System.out::println);
        System.out.println("Saldo: R$ " + conta.getSaldo());
    }

    private static void aplicarRendimento() {
        Conta conta = carteira.obterConta(perguntar("Número da conta: "));
        if (!(conta instanceof ContaRendimento rendimento)) {
            System.out.println("Esta conta não é do tipo rendimento.");
            return;
        }
        rendimento.aplicarRendimento();
        System.out.println("Rendimento aplicado. Saldo atual: R$ " + rendimento.getSaldo());
    }

    private static void emitirCartao() {
        Cliente titular = lerCliente();
        BigDecimal limite = lerValor("Limite do cartão (R$): ", false);
        CartaoCredito cartao = carteira.emitirCartao(titular, limite);
        System.out.println("Cartão emitido: " + cartao.getNumero() + " (limite R$ " + limite + ")");
    }

    private static void comprarCartao() {
        CartaoCredito cartao = carteira.obterCartao(perguntar("Número do cartão: "));
        String descricao = perguntar("Descrição da compra: ");
        cartao.comprar(lerValor("Valor (R$): ", false), descricao);
        System.out.println("Fatura atual: R$ " + cartao.getFatura()
                + " | Limite disponível: R$ " + cartao.getLimiteDisponivel());
    }

    private static void pagarFatura() {
        String numeroCartao = perguntar("Número do cartão: ");
        String numeroConta = perguntar("Conta para pagamento: ");
        carteira.pagarFatura(numeroCartao, numeroConta);
        System.out.println("Fatura paga.");
    }

    // ---------- auxiliares de leitura ----------

    private static Cliente lerCliente() {
        String nome = perguntar("Nome do titular: ");
        String cpf = perguntar("CPF (somente números): ");
        return new Cliente(nome, cpf);
    }

    private static BigDecimal lerValor(String rotulo, boolean aceitaZero) {
        String texto = perguntar(rotulo).replace(",", ".");
        try {
            BigDecimal valor = new BigDecimal(texto);
            if (valor.signum() < 0 || (!aceitaZero && valor.signum() == 0)) {
                throw new IllegalArgumentException("Valor inválido.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número válido.");
        }
    }

    private static String perguntar(String rotulo) {
        System.out.print(rotulo);
        return entrada.nextLine().trim();
    }
}
