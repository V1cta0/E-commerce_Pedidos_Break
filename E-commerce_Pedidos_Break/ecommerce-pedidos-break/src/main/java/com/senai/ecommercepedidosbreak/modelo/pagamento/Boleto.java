package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Boleto extends FormaPagamento {

    private String codigoDeBarras;
    private LocalDate dataDeVencimento;

    public Boleto(BigDecimal valor, LocalDate dataDeVencimento) {
        super(valor);
        setDataDeVencimento(dataDeVencimento);
        this.codigoDeBarras = gerarCodigoDeBarras();
    }

    public void setDataDeVencimento(LocalDate dataDeVencimento) {
        this.dataDeVencimento = Validador.dataNaoPassada(dataDeVencimento, "data de vencimento");
    }

    private String gerarCodigoDeBarras() {
        return "23790" + System.nanoTime() % 100000000000L;
    }

    public String getCodigoDeBarras() {
        return codigoDeBarras;
    }

    public LocalDate getDataDeVencimento() {
        return dataDeVencimento;
    }

    @Override
    public String getNomeDaForma() {
        return "Boleto";
    }

    @Override
    public void processar() throws PagamentoRecusadoException {
        
        if (dataDeVencimento.isBefore(LocalDate.now())) {
            throw new PagamentoRecusadoException(getNomeDaForma(), getValor(),
                    String.format(Mensagens.MOTIVO_BOLETO_VENCIDO, dataDeVencimento));
        }
        
        System.out.println("Boleto gerado, código " + codigoDeBarras
                + ", vencimento em " + dataDeVencimento);
        marcarComoProcessado();
    }

    @Override
    public String getResumo() {
        return super.getResumo() + " (vence em " + dataDeVencimento + ")";
    }
}
