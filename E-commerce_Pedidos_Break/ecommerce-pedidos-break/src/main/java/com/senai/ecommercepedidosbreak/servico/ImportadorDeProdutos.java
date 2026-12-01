package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ImportacaoException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ImportadorDeProdutos {

    public record ResultadoImportacao(List<Produto> importados, List<String> erros) {
    }

    public ResultadoImportacao importar(Path arquivo) throws ImportacaoException {
        Validador.obrigatorio(arquivo, "arquivo");
        List<Produto> importados = new ArrayList<>();
        List<String> erros = new ArrayList<>();

        try (BufferedReader leitor = Files.newBufferedReader(arquivo)) {
            String linha;
            int numeroDaLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroDaLinha++;
                if (linha.isBlank() || linha.startsWith("#")) {
                    continue;
                }
                try {
                    importados.add(converter(linha));
                } catch (IllegalArgumentException e) {
                    erros.add(String.format(Mensagens.IMPORTACAO_LINHA_IGNORADA, numeroDaLinha, e.getMessage()));
                }
            }
        } catch (IOException e) {
            
            throw new ImportacaoException(arquivo.toString(), e);
        }
        return new ResultadoImportacao(importados, erros);
    }

    private Produto converter(String linha) {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            throw new IllegalArgumentException(String.format(Mensagens.IMPORTACAO_CAMPOS, campos.length));
        }
        BigDecimal preco = lerPreco(campos[2]);
        int estoque = lerInteiro(campos[3], "estoque");
        return new Produto(campos[0], campos[1], preco, estoque);
    }

    private BigDecimal lerPreco(String texto) {
        try {
            return new BigDecimal(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(String.format(Mensagens.IMPORTACAO_NUMERO, texto, "preço"), e);
        }
    }

    private int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(String.format(Mensagens.IMPORTACAO_NUMERO, texto, campo), e);
        }
    }
}
