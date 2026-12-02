package com.senai.ecommercepedidosbreak.persistencia;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Endereco;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.ItemPedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import com.senai.ecommercepedidosbreak.servico.ClienteServico;
import com.senai.ecommercepedidosbreak.servico.PedidoServico;
import com.senai.ecommercepedidosbreak.servico.PedidoServico.ItemSolicitado;
import com.senai.ecommercepedidosbreak.servico.ProdutoServico;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integração com banco de verdade (H2 em modo MySQL): serviços Spring + repositórios + schema.sql.
 * Os testes NÃO são @Transactional de propósito: queremos ver o commit e o rollback acontecerem de verdade,
 * como em produção. Por isso o banco é limpo antes e depois de cada teste.
 *
 * Mapeia as políticas da Aula 13: CASCADE (pedido -> itens), RESTRICT (cliente -> pedido e produto -> item),
 * soft delete do produto, transação "tudo ou nada" e conflito de versão.
 */
@SpringBootTest
class PersistenciaIT {

    @Autowired
    ClienteServico clienteServico;
    @Autowired
    ProdutoServico produtoServico;
    @Autowired
    PedidoServico pedidoServico;
    @Autowired
    ClienteRepository clienteRepo;
    @Autowired
    ProdutoRepository produtoRepo;
    @Autowired
    PedidoRepository pedidoRepo;
    @Autowired
    ItemPedidoRepository itemRepo;

    private static final String CPF_DA_ANA = "123.456.789-00";

    private Cliente ana;
    private Produto notebook;

    private void limparBanco() {
        pedidoRepo.deleteAll();      // os itens vão junto (cascade)
        itemRepo.deleteAll();
        produtoRepo.deleteAll();
        clienteRepo.deleteAll();
    }

    @AfterEach
    void limparDepois() {
        limparBanco();
    }

    @BeforeEach
    void prepararCenario() throws Exception {
        limparBanco();               // começa sempre de um banco vazio, na ordem certa
        ana = clienteServico.cadastrar("Ana Souza", CPF_DA_ANA, "ana@email.com", null);
        notebook = produtoServico.cadastrar(new Produto("NOT-001", "Notebook", new BigDecimal("3000.00"), 5));
    }

    private int estoqueNoBanco(Long produtoId) {
        return produtoRepo.findById(produtoId).orElseThrow().getQuantidadeEmEstoque();
    }

    private Pedido pedidoNoBanco(String numero) {
        return pedidoRepo.findByNumero(numero).orElseThrow();
    }

    private Pedido criarPedidoDeNotebooks(int quantidade) throws Exception {
        return pedidoServico.criar(CPF_DA_ANA, List.of(new ItemSolicitado(notebook.getId(), quantidade)));
    }

    // ---------------------------------------------------------------- Create / Read

    @Test
    @DisplayName("Deve gravar o cliente com endereço e com auditoria preenchida")
    void deveGravarClienteComEndereco() throws Exception {
        ana.setEndereco(new Endereco("Rua das Flores", "123", "Ji-Paraná", "ro", "76900-000"));
        clienteServico.atualizar(ana);

        Cliente lido = clienteRepo.findById(ana.getId()).orElseThrow();

        assertAll(
                () -> assertEquals("12345678900", lido.getDocumento()),
                () -> assertEquals("Ji-Paraná", lido.getEndereco().getCidade()),
                () -> assertEquals("RO", lido.getEndereco().getUf()),
                () -> assertNotNull(lido.getAtualizadoEm()),
                () -> assertEquals(1L, lido.getVersao()));
    }

    @Test
    @DisplayName("Deve recusar cliente com documento ou e-mail repetido")
    void deveRecusarClienteDuplicado() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> clienteServico.cadastrar("Outra Ana", "12345678900", "outra@email.com", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> clienteServico.cadastrar("Outra Ana", "987.654.321-00", "ana@email.com", null)),
                () -> assertEquals(1, clienteRepo.count()));
    }

    @Test
    @DisplayName("UNIQUE no banco: gravar o mesmo CPF por fora do serviço também é recusado")
    void deveRecusarDocumentoRepetidoNoBanco() {
        assertThrows(DataIntegrityViolationException.class,
                () -> clienteRepo.saveAndFlush(new Cliente("Clone", "12345678900", "clone@email.com")));
    }

    // ---------------------------------------------------------------- transação

    @Test
    @DisplayName("Deve criar o pedido, gravar os itens e baixar o estoque na mesma transação")
    void deveCriarPedidoCompleto() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(2);

        assertAll(
                () -> assertNotNull(criado.getId()),
                () -> assertEquals(1, pedidoRepo.count()),
                () -> assertEquals(1, itemRepo.count()),
                () -> assertEquals(3, estoqueNoBanco(notebook.getId())),
                () -> assertEquals(SituacaoPedido.ABERTO, pedidoNoBanco(criado.getNumero()).getSituacao()));
    }

    @Test
    @DisplayName("ROLLBACK: se o segundo item falha por falta de estoque, nada é gravado e o estoque fica intacto")
    void deveDesfazerTudoQuandoUmItemFalha() throws Exception {
        Produto mouse = produtoServico.cadastrar(new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10));
        Produto raro = produtoServico.cadastrar(new Produto("RAR-001", "Item raro", new BigDecimal("50.00"), 1));

        assertThrows(EstoqueInsuficienteException.class, () -> pedidoServico.criar(CPF_DA_ANA,
                List.of(new ItemSolicitado(mouse.getId(), 3), new ItemSolicitado(raro.getId(), 2))));

        assertAll(
                () -> assertEquals(0, pedidoRepo.count()),
                () -> assertEquals(0, itemRepo.count()),
                () -> assertEquals(10, estoqueNoBanco(mouse.getId())),
                () -> assertEquals(1, estoqueNoBanco(raro.getId())));
    }

    @Test
    @DisplayName("ROLLBACK: produto inativo no meio do pedido também desfaz tudo")
    void deveDesfazerTudoComProdutoInativo() throws Exception {
        Produto mouse = produtoServico.cadastrar(new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10));
        produtoServico.inativar(mouse.getId());

        assertThrows(EstoqueInsuficienteException.class, () -> pedidoServico.criar(CPF_DA_ANA,
                List.of(new ItemSolicitado(notebook.getId(), 1), new ItemSolicitado(mouse.getId(), 1))));

        assertAll(
                () -> assertEquals(0, pedidoRepo.count()),
                () -> assertEquals(5, estoqueNoBanco(notebook.getId())));
    }

    // ---------------------------------------------------------------- pagamento

    @Test
    @DisplayName("Deve persistir o pagamento aprovado: situação, forma e data")
    void devePersistirPagamento() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(2);

        pedidoServico.pagar(criado.getNumero(), new Pix(new BigDecimal("6000.00"), "ana@email.com"));

        Pedido lido = pedidoNoBanco(criado.getNumero());
        assertAll(
                () -> assertEquals(SituacaoPedido.PAGO, lido.getSituacao()),
                () -> assertEquals("Pix", lido.getNomeDaFormaDePagamento()),
                () -> assertNotNull(lido.getDataDoPagamento()),
                () -> assertEquals(3, estoqueNoBanco(notebook.getId())));
    }

    @Test
    @DisplayName("Pagamento recusado não altera nada no banco")
    void deveManterPedidoAbertoNoBancoQuandoRecusado() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(1);
        CartaoCredito recusado = new CartaoCredito(new BigDecimal("3000.00"), "**** 0000", "Visa", 1);

        assertThrows(PagamentoRecusadoException.class, () -> pedidoServico.pagar(criado.getNumero(), recusado));

        Pedido lido = pedidoNoBanco(criado.getNumero());
        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, lido.getSituacao()),
                () -> assertNull(lido.getNomeDaFormaDePagamento()),
                () -> assertNull(lido.getDataDoPagamento()));
    }

    // ---------------------------------------------------------------- políticas de exclusão

    @Test
    @DisplayName("Pedido pago não se exclui: cancela-se, e o estoque volta")
    void deveCancelarPedidoPagoEmVezDeExcluir() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(2);
        pedidoServico.pagar(criado.getNumero(), new Pix(new BigDecimal("6000.00"), "ana@email.com"));

        assertThrows(IllegalStateException.class, () -> pedidoServico.excluir(criado.getNumero()));
        assertEquals(1, pedidoRepo.count());

        pedidoServico.cancelar(criado.getNumero());

        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, pedidoNoBanco(criado.getNumero()).getSituacao()),
                () -> assertEquals(5, estoqueNoBanco(notebook.getId())),
                () -> assertEquals(1, pedidoRepo.count()));
    }

    @Test
    @DisplayName("CASCADE: excluir pedido aberto leva os itens junto e devolve o estoque")
    void deveExcluirPedidoAbertoComOsItens() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(2);
        assertEquals(1, itemRepo.count());

        pedidoServico.excluir(criado.getNumero());

        assertAll(
                () -> assertEquals(0, pedidoRepo.count()),
                () -> assertEquals(0, itemRepo.count()),
                () -> assertEquals(5, estoqueNoBanco(notebook.getId())));
    }

    @Test
    @DisplayName("RESTRICT + soft delete: produto vendido não é excluído, mas pode ser inativado e reativado")
    void deveInativarProdutoVendidoEmVezDeExcluir() throws Exception {
        criarPedidoDeNotebooks(1);

        IllegalStateException recusa = assertThrows(IllegalStateException.class,
                () -> produtoServico.excluir(notebook.getId()));
        assertTrue(recusa.getMessage().contains("está em pedidos"));

        produtoServico.inativar(notebook.getId());
        assertAll(
                () -> assertTrue(produtoRepo.existsById(notebook.getId())),
                () -> assertFalse(produtoServico.listarAtivos().stream()
                        .anyMatch(p -> p.getId().equals(notebook.getId()))));

        produtoServico.reativar(notebook.getId());
        assertTrue(produtoServico.listarAtivos().stream().anyMatch(p -> p.getId().equals(notebook.getId())));
    }

    @Test
    @DisplayName("Produto que nunca foi vendido pode ser excluído de verdade")
    void deveExcluirProdutoNuncaVendido() throws Exception {
        produtoServico.excluir(notebook.getId());

        assertFalse(produtoRepo.existsById(notebook.getId()));
    }

    @Test
    @DisplayName("Segunda linha de defesa: o banco recusa apagar produto vendido mesmo por fora do serviço")
    void deveRecusarExclusaoDeProdutoVendidoNoBanco() throws Exception {
        criarPedidoDeNotebooks(1);

        assertThrows(DataIntegrityViolationException.class, () -> produtoRepo.deleteById(notebook.getId()));
        assertTrue(produtoRepo.existsById(notebook.getId()));
    }

    @Test
    @DisplayName("RESTRICT: cliente com pedidos não é excluído; sem pedidos, é")
    void deveProtegerClienteComPedidos() throws Exception {
        Pedido criado = criarPedidoDeNotebooks(1);

        IllegalStateException recusa = assertThrows(IllegalStateException.class,
                () -> clienteServico.remover(ana.getId()));
        assertTrue(recusa.getMessage().contains("tem pedidos"));
        assertTrue(clienteRepo.existsById(ana.getId()));

        pedidoServico.excluir(criado.getNumero());
        clienteServico.remover(ana.getId());
        assertFalse(clienteRepo.existsById(ana.getId()));
    }

    @Test
    @DisplayName("Segunda linha de defesa: o banco recusa apagar cliente com pedidos mesmo por fora do serviço")
    void deveRecusarExclusaoDeClienteComPedidosNoBanco() throws Exception {
        criarPedidoDeNotebooks(1);

        assertThrows(DataIntegrityViolationException.class, () -> clienteRepo.deleteById(ana.getId()));
    }

    // ---------------------------------------------------------------- Update

    @Test
    @DisplayName("Atualização parcial: ajustar o estoque não mexe no resto da linha")
    void deveAjustarSomenteOEstoque() throws Exception {
        produtoServico.ajustarEstoque(notebook.getId(), 42);

        Produto lido = produtoRepo.findById(notebook.getId()).orElseThrow();
        assertAll(
                () -> assertEquals(42, lido.getQuantidadeEmEstoque()),
                () -> assertEquals("Notebook", lido.getNome()),
                () -> assertEquals(0, new BigDecimal("3000.00").compareTo(lido.getPreco())),
                () -> assertEquals(1L, lido.getVersao()));
    }

    @Test
    @DisplayName("Conflito de versão: a segunda edição sobre uma cópia velha vira mensagem de negócio")
    void deveTraduzirConflitoDeVersao() throws Exception {
        Produto copiaDaAna = produtoServico.buscar(notebook.getId());
        Produto copiaDoBruno = produtoServico.buscar(notebook.getId());

        copiaDaAna.setPreco(new BigDecimal("2900.00"));
        produtoServico.atualizar(copiaDaAna);

        copiaDoBruno.setPreco(new BigDecimal("2700.00"));
        RepositorioException e = assertThrows(RepositorioException.class,
                () -> produtoServico.atualizar(copiaDoBruno));

        assertAll(
                () -> assertTrue(e.getMessage().contains("alterado por outra pessoa")),
                () -> assertEquals(0, new BigDecimal("2900.00")
                        .compareTo(produtoRepo.findById(notebook.getId()).orElseThrow().getPreco())));
    }

    @Test
    @DisplayName("Listagens: por cliente (com itens carregados) e paginada de produtos ativos")
    void deveListar() throws Exception {
        criarPedidoDeNotebooks(1);

        List<Pedido> doCliente = pedidoServico.listarPorCliente(ana.getId());

        assertAll(
                () -> assertEquals(1, doCliente.size()),
                () -> assertEquals(1, doCliente.get(0).getItens().size()),
                () -> assertEquals(1, produtoServico.listarAtivos(0, 10).getTotalElements()),
                () -> assertEquals(1, pedidoServico.listarPorSituacao(SituacaoPedido.ABERTO).size()));
    }
}
