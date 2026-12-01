package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ECommerceException;
import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.excecao.PedidoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.FormaPagamento;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import com.senai.ecommercepedidosbreak.util.PedidoUtils;
import com.senai.ecommercepedidosbreak.util.Validador;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Orquestra o pedido. É aqui que mora a fronteira transacional: criar o pedido, gravar os itens e baixar
 * o estoque são UMA operação de negócio (Aula 13) - ou acontece por inteiro, ou nada é gravado.
 *
 * As exceções de negócio são checked (Aula 09) e por isso cada método de escrita declara
 * rollbackFor = ECommerceException.class: sem isso, uma EstoqueInsuficienteException lançada no meio
 * do laço faria COMMIT do que já tinha sido feito.
 */
@Service
public class PedidoServico {

    private static final int TENTATIVAS_NUMERO_DO_PEDIDO = 10;

    /** O que o cliente quer comprar: o produto e quantas unidades. */
    public record ItemSolicitado(Long produtoId, int quantidade) {
    }

    private final PedidoRepository pedidos;
    private final ProdutoRepository produtos;
    private final ClienteRepository clientes;
    private final EmissorDeComprovante comprovantes;

    public PedidoServico(PedidoRepository pedidos, ProdutoRepository produtos,
                         ClienteRepository clientes, EmissorDeComprovante comprovantes) {
        this.pedidos = pedidos;
        this.produtos = produtos;
        this.clientes = clientes;
        this.comprovantes = comprovantes;
    }

    /**
     * Cria o pedido com todos os itens. O estoque de cada produto é reservado ao adicionar o item;
     * se qualquer item falhar (produto inexistente, estoque insuficiente), a transação desfaz tudo.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido criar(String documentoDoCliente, List<ItemSolicitado> solicitados)
            throws ClienteNaoEncontradoException, ProdutoNaoEncontradoException, EstoqueInsuficienteException {
        if (solicitados == null || solicitados.isEmpty()) {
            throw new IllegalArgumentException(Mensagens.PEDIDO_SEM_ITENS_SOLICITADOS);
        }
        Cliente cliente = clientes.findByDocumento(Validador.documento(documentoDoCliente))
                .orElseThrow(() -> new ClienteNaoEncontradoException(documentoDoCliente));

        Pedido pedido = new Pedido(gerarNumeroUnico(), cliente);
        for (ItemSolicitado solicitado : solicitados) {
            Produto produto = produtos.findById(solicitado.produtoId())
                    .orElseThrow(() -> new ProdutoNaoEncontradoException(solicitado.produtoId()));
            pedido.adicionarItem(produto, solicitado.quantidade());
        }
        return pedidos.save(pedido);
    }

    /**
     * Acrescenta um item a um pedido que ainda está ABERTO. O estoque é reservado na hora; pedido
     * que não está aberto responde IllegalStateException (conflito de estado).
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido adicionarItem(String numero, Long produtoId, int quantidade)
            throws PedidoNaoEncontradoException, ProdutoNaoEncontradoException, EstoqueInsuficienteException {
        Pedido pedido = localizarComItens(numero);
        Validador.obrigatorio(produtoId, "id do produto");
        Produto produto = produtos.findById(produtoId)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(produtoId));
        pedido.adicionarItem(produto, quantidade);
        return pedidos.saveAndFlush(pedido);
    }

    /**
     * Paga o pedido. Se a forma de pagamento recusar, a exceção sobe ANTES de qualquer gravação e
     * nenhum comprovante é emitido. O comprovante só sai depois do pedido gravado como PAGO.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido pagar(String numero, FormaPagamento forma)
            throws PedidoNaoEncontradoException, PagamentoRecusadoException {
        Pedido pedido = localizarComItens(numero);
        pedido.pagar(forma);
        Pedido salvo = pedidos.save(pedido);
        comprovantes.emitir(salvo);
        return salvo;
    }

    /** Muda a situação por pedido da API (PATCH): só ENVIADO e CANCELADO são transições pedidas de fora. */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido alterarSituacao(String numero, SituacaoPedido nova) throws PedidoNaoEncontradoException {
        Validador.obrigatorio(nova, "situação");
        return switch (nova) {
            case ENVIADO -> enviar(numero);
            case CANCELADO -> cancelar(numero);
            default -> throw new IllegalArgumentException(String.format(Mensagens.TRANSICAO_NAO_PERMITIDA, nova));
        };
    }

    /** Pedido pago vira ENVIADO. */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido enviar(String numero) throws PedidoNaoEncontradoException {
        Pedido pedido = localizarComItens(numero);
        pedido.finalizar();
        return pedidos.save(pedido);
    }

    /** Pedido pago não se exclui: cancela-se. O estoque reservado volta para as prateleiras. */
    @Transactional(rollbackFor = ECommerceException.class)
    public Pedido cancelar(String numero) throws PedidoNaoEncontradoException {
        Pedido pedido = localizarComItens(numero);
        pedido.cancelar();
        return pedidos.save(pedido);
    }

    /**
     * Exclusão física, só para pedido ABERTO (devolve o estoque reservado antes) ou já CANCELADO.
     * Os itens vão junto, por composição (CASCADE). Pedido pago, enviado ou entregue: cancele em vez de excluir.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public void excluir(String numero) throws PedidoNaoEncontradoException {
        Pedido pedido = localizarComItens(numero);
        if (pedido.getSituacao() == SituacaoPedido.ABERTO) {
            pedido.cancelar();
        } else if (pedido.getSituacao() != SituacaoPedido.CANCELADO) {
            throw new IllegalStateException(
                    String.format(Mensagens.PEDIDO_NAO_EXCLUIVEL, numero, pedido.getSituacao()));
        }
        pedidos.delete(pedido);
    }

    @Transactional(readOnly = true)
    public Pedido buscar(String numero) throws PedidoNaoEncontradoException {
        return localizarComItens(numero);
    }

    /** O pagamento é um sub-recurso do pedido: só existe depois que o pedido foi pago. */
    @Transactional(readOnly = true)
    public Pedido buscarPago(String numero) throws PedidoNaoEncontradoException, PagamentoNaoEncontradoException {
        Pedido pedido = localizarComItens(numero);
        if (pedido.getNomeDaFormaDePagamento() == null) {
            throw new PagamentoNaoEncontradoException(pedido.getNumero());
        }
        return pedido;
    }

    /** Listagem com filtros opcionais (cliente e/ou situação); sem filtro, devolve todos, do mais recente ao mais antigo. */
    @Transactional(readOnly = true)
    public List<Pedido> listar(Long clienteId, SituacaoPedido situacao) {
        List<Pedido> base = clienteId != null ? pedidos.buscarComItensPorCliente(clienteId)
                : situacao != null ? pedidos.findBySituacao(situacao)
                : pedidos.buscarTodosComItens();
        if (clienteId != null && situacao != null) {
            return base.stream().filter(p -> p.getSituacao() == situacao).toList();
        }
        return base;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(Long clienteId) {
        Validador.obrigatorio(clienteId, "id do cliente");
        return pedidos.buscarComItensPorCliente(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorSituacao(SituacaoPedido situacao) {
        Validador.obrigatorio(situacao, "situação");
        return pedidos.findBySituacao(situacao);
    }

    private Pedido localizarComItens(String numero) throws PedidoNaoEncontradoException {
        String chave = Validador.textoObrigatorio(numero, "número do pedido");
        return pedidos.buscarComItensPorNumero(chave)
                .orElseThrow(() -> new PedidoNaoEncontradoException(chave));
    }

    private String gerarNumeroUnico() {
        int ano = LocalDate.now().getYear();
        for (int tentativa = 0; tentativa < TENTATIVAS_NUMERO_DO_PEDIDO; tentativa++) {
            String numero = PedidoUtils.gerarNumeroDoPedido(ano);
            if (!pedidos.existsByNumero(numero)) {
                return numero;
            }
        }
        throw new RepositorioException(String.format(Mensagens.FALHA_AO_GRAVAR, "o pedido"));
    }
}
