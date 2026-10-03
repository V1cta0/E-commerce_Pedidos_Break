package com.senai.ecommercepedidosbreak.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.modelo.ItemPedido;

public final class PedidoUtils {

    private static final Random ALEATORIO = new Random();

    private static final BigDecimal VALOR_FRETE_POR_KG = new BigDecimal("8.00");
    private static final BigDecimal FRETE_MINIMO = new BigDecimal("15.00");
    private static final BigDecimal FRETE_GRATIS_ACIMA_DE = new BigDecimal("300.00");

    private static final BigDecimal DESCONTO_MAXIMO = new BigDecimal("100.00");

    private PedidoUtils() {
    }

    public static String gerarNumeroDoPedido(int ano) {
        Validador.inteiroPositivo(ano, "ano");
        int sequencial = ALEATORIO.nextInt(100000);
        return String.format("PED-%d-%05d", ano, sequencial);
    }

    public static BigDecimal calcularSubtotal(List<ItemPedido> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException(Mensagens.PEDIDO_SEM_ITENS_SUBTOTAL);
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            subtotal = subtotal.add(item.calcularSubtotal());
        }
        return subtotal;
    }

    public static BigDecimal calcularFrete(double pesoTotalEmKg, BigDecimal subtotal) {
        Validador.decimalPositivo(pesoTotalEmKg, "peso total (kg)");
        if (subtotal != null && subtotal.compareTo(FRETE_GRATIS_ACIMA_DE) >= 0) {
            return BigDecimal.ZERO;
        }
        int quilosCobrados = (int) Math.ceil(pesoTotalEmKg);
        BigDecimal frete = VALOR_FRETE_POR_KG.multiply(BigDecimal.valueOf(quilosCobrados));
        return frete.max(FRETE_MINIMO);
    }

    public static BigDecimal calcularDesconto(BigDecimal subtotal, BigDecimal taxaPercentual) {
        Validador.naoNegativo(subtotal, "subtotal");
        Validador.naoNegativo(taxaPercentual, "taxa de desconto");
        if (taxaPercentual.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException(String.format(Mensagens.TAXA_ACIMA_DO_MAXIMO, taxaPercentual));
        }
        BigDecimal desconto = subtotal.multiply(taxaPercentual)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return desconto.min(DESCONTO_MAXIMO);
    }

    public static String formatarLinhaDoRecibo(String nomeProduto, int quantidade,
                                                BigDecimal precoUnitario, BigDecimal subtotalDoItem) {
        return String.format("%-20s x%-3d R$ %-10s R$ %s",
                nomeProduto, quantidade, precoUnitario, subtotalDoItem);
    }

    public static String montarRecibo(List<ItemPedido> itens) {
        StringBuilder recibo = new StringBuilder();
        for (ItemPedido item : itens) {
            recibo.append(formatarLinhaDoRecibo(
                            item.getProduto().getNome(), item.getQuantidade(),
                            item.getPrecoPraticado(), item.calcularSubtotal()))
                    .append(System.lineSeparator());
        }
        recibo.append("TOTAL: R$ ").append(calcularSubtotal(itens));
        return recibo.toString();
    }

    public static String normalizarNome(String nome) {
        String[] palavras = Validador.textoObrigatorio(nome, "nome").toLowerCase().split("\\s+");
        StringBuilder normalizado = new StringBuilder();
        for (String palavra : palavras) {
            normalizado.append(Character.toUpperCase(palavra.charAt(0)))
                    .append(palavra.substring(1))
                    .append(" ");
        }
        return normalizado.toString().trim();
    }
}
