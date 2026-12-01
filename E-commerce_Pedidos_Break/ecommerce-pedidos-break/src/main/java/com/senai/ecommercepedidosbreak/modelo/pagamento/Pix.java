package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;

public class Pix extends FormaPagamento {

    private String chave;

    public Pix(BigDecimal valor, String chave) {
        super(valor);
        setChave(chave);
    }

    public void setChave(String chave) {
        this.chave = Validador.textoObrigatorio(chave, "chave Pix");
    }

    public String getChave() {
        return chave;
    }

    @Override
    public String getNomeDaForma() {
        return "Pix";
    }

    @Override
    public void processar() throws PagamentoRecusadoException {
        
        System.out.println("Processando Pix para a chave " + chave);
        marcarComoProcessado();
    }

    @Override
    public String getResumo() {
        return super.getResumo() + " (chave " + chave + ")";
    }
}
