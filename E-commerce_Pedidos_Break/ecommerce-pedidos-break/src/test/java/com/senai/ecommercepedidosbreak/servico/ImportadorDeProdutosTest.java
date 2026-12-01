package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ImportacaoException;
import com.senai.ecommercepedidosbreak.servico.ImportadorDeProdutos.ResultadoImportacao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImportadorDeProdutosTest {

    private final ImportadorDeProdutos importador = new ImportadorDeProdutos();

    private Path escrever(Path pasta, String conteudo) throws IOException {
        return Files.writeString(pasta.resolve("produtos.csv"), conteudo);
    }

    @Test
    @DisplayName("Deve importar linhas válidas ignorando comentários e linhas em branco")
    void deveImportarLinhasValidas(@TempDir Path pasta) throws Exception {
        Path arquivo = escrever(pasta, "# codigo;nome;preco;estoque\n\nTEC-1;Teclado;199.90;10\nMOU-1;Mouse;89.90;5\n");
        ResultadoImportacao r = importador.importar(arquivo);
        assertAll(
                () -> assertEquals(2, r.importados().size()),
                () -> assertTrue(r.erros().isEmpty()),
                () -> assertEquals("TEC-1", r.importados().get(0).getCodigo()),
                () -> assertEquals(5, r.importados().get(1).getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve registrar o erro da linha ruim e seguir importando as boas")
    void deveSeguirImportandoAposLinhaRuim(@TempDir Path pasta) throws Exception {
        Path arquivo = escrever(pasta, "TEC-1;Teclado;199.90;10\nsó;tres;campos\nMOU-1;Mouse;abc;5\n"
                + "MON-1;Monitor;500;xyz\nFON-1;Fone;-5;2\nCAB-1;Cabo;10;3\n");
        ResultadoImportacao r = importador.importar(arquivo);
        assertAll(
                () -> assertEquals(2, r.importados().size()),
                () -> assertEquals(4, r.erros().size()),
                () -> assertTrue(r.erros().get(0).startsWith("Linha 2 ignorada")),
                () -> assertTrue(r.erros().get(0).contains("3 campo(s)")),
                () -> assertTrue(r.erros().get(1).contains("'abc' não é um número válido para preço")),
                () -> assertTrue(r.erros().get(2).contains("para estoque")),
                () -> assertTrue(r.erros().get(3).contains("não pode ser negativo")));
    }

    @Test
    @DisplayName("Deve lançar ImportacaoException com a causa quando o arquivo não existe")
    void deveFalharQuandoArquivoNaoExiste(@TempDir Path pasta) {
        Path inexistente = pasta.resolve("nao-existe.csv");
        ImportacaoException e = assertThrows(ImportacaoException.class, () -> importador.importar(inexistente));
        assertAll(
                () -> assertTrue(e.getMessage().contains("nao-existe.csv")),
                () -> assertInstanceOf(IOException.class, e.getCause()));
    }

    @Test
    @DisplayName("Deve rejeitar caminho nulo")
    void deveRejeitarCaminhoNulo() {
        assertThrows(IllegalArgumentException.class, () -> importador.importar(null));
    }
}
