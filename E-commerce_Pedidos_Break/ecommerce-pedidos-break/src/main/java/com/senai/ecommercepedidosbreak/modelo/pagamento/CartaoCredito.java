package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.io.IOException;
import java.math.BigDecimal;

public class CartaoCredito extends FormaPagamento {

    private static final int MAXIMO_DE_PARCELAS = 12;

    static final String FINAL_RECUSADO_PELA_OPERADORA = "0000";
    
    static final String FINAL_OPERADORA_FORA_DO_AR = "9999";

    private String numeroMascarado;
    private String bandeira;
    private int quantidadeDeParcelas;

    public CartaoCredito(BigDecimal valor, String numeroMascarado, String bandeira, int quantidadeDeParcelas) {
        super(valor);
        setNumeroMascarado(numeroMascarado);
        setBandeira(bandeira);
        setQuantidadeDeParcelas(quantidadeDeParcelas);
    }

    public void setNumeroMascarado(String numeroMascarado) {
        String numero = Validador.textoObrigatorio(numeroMascarado, "número do cartão");
        if (!numero.matches(".*\\d{4}$")) {
            throw new IllegalArgumentException(String.format(Mensagens.CARTAO_INVALIDO, numeroMascarado));
        }
        this.numeroMascarado = numero;
    }

    public void setBandeira(String bandeira) {
        this.bandeira = Validador.textoObrigatorio(bandeira, "bandeira");
    }

    public void setQuantidadeDeParcelas(int quantidadeDeParcelas) {
        this.quantidadeDeParcelas = Validador.inteiroEntre(
                quantidadeDeParcelas, 1, MAXIMO_DE_PARCELAS, "quantidade de parcelas");
    }

    public String getBandeira() {
        return bandeira;
    }

    public int getQuantidadeDeParcelas() {
        return quantidadeDeParcelas;
    }

    @Override
    public String getNomeDaForma() {
        return "Cartão de crédito";
    }

    @Override
    public void processar() throws PagamentoRecusadoException {
        try {
            consultarOperadora();
        } catch (IOException e) {

            throw new PagamentoRecusadoException(getNomeDaForma(), getValor(),
                    Mensagens.MOTIVO_GATEWAY_INDISPONIVEL, e);
        }
        if (numeroMascarado.endsWith(FINAL_RECUSADO_PELA_OPERADORA)) {
            throw new PagamentoRecusadoException(getNomeDaForma(), getValor(),
                    Mensagens.MOTIVO_CARTAO_NAO_AUTORIZADO);
        }
        System.out.println("Processando cartão " + bandeira + " " + numeroMascarado
                + " em " + quantidadeDeParcelas + "x");
        marcarComoProcessado();
    }

    private void consultarOperadora() throws IOException {
        if (numeroMascarado.endsWith(FINAL_OPERADORA_FORA_DO_AR)) {
            throw new IOException("Timeout ao contatar a operadora (simulação)");
        }
    }

    @Override
    public String getResumo() {
        return super.getResumo() + " (" + quantidadeDeParcelas + "x no " + bandeira + ")";
    }
}
