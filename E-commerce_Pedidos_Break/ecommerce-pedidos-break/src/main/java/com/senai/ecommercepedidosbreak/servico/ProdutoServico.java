package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ECommerceException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.ProdutoDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.repositorio.ItemPedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import com.senai.ecommercepedidosbreak.util.Validador;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Regras do produto. Política de exclusão: RESTRICT + soft delete. Produto vendido nunca é apagado
 * (o pedido antigo precisa dele): é inativado. Só quem nunca foi vendido pode ser excluído de verdade.
 *
 * Os métodos que lançam exceção checked declaram rollbackFor: sem ele o Spring daria COMMIT (Aula 14).
 */
@Service
public class ProdutoServico {

    private final ProdutoRepository produtos;
    private final ItemPedidoRepository itens;

    public ProdutoServico(ProdutoRepository produtos, ItemPedidoRepository itens) {
        this.produtos = produtos;
        this.itens = itens;
    }

    @Transactional(rollbackFor = ECommerceException.class)
    public Produto cadastrar(Produto produto) throws ProdutoDuplicadoException {
        Validador.obrigatorio(produto, "produto");
        if (produtos.existsByCodigo(produto.getCodigo()) || produtos.existsByNome(produto.getNome())) {
            throw new ProdutoDuplicadoException(produto.getCodigo(), produto.getNome());
        }
        return produtos.save(produto);
    }

    @Transactional(readOnly = true)
    public Produto buscar(Long id) throws ProdutoNaoEncontradoException {
        Validador.obrigatorio(id, "id do produto");
        return produtos.findById(id).orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtos.findAll();
    }

    /** Listagem com filtros opcionais da API: trecho do nome e/ou somente ativos. */
    @Transactional(readOnly = true)
    public List<Produto> listar(String trechoDoNome, boolean somenteAtivos) {
        List<Produto> base = (trechoDoNome == null || trechoDoNome.isBlank())
                ? produtos.findAll() : buscarPorNome(trechoDoNome);
        return somenteAtivos ? base.stream().filter(Produto::isAtivo).toList() : base;
    }

    /** A vitrine: só produto ativo. O filtro do soft delete mora aqui e no repositório, em um lugar só. */
    @Transactional(readOnly = true)
    public List<Produto> listarAtivos() {
        return produtos.findByAtivoTrue();
    }

    /** Listagem paginada (LIMIT e OFFSET) para catálogos grandes. A primeira página é a 0. */
    @Transactional(readOnly = true)
    public Page<Produto> listarAtivos(int pagina, int tamanho) {
        Validador.inteiroNaoNegativo(pagina, "página");
        Validador.inteiroPositivo(tamanho, "tamanho da página");
        return produtos.findByAtivoTrue(PageRequest.of(pagina, tamanho, Sort.by("nome")));
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorNome(String trecho) {
        return produtos.findByNomeContainingIgnoreCase(Validador.textoObrigatorio(trecho, "trecho do nome"));
    }

    /**
     * Atualiza um produto que já existe. Id validado antes de alterar; produto inexistente nunca finge
     * que gravou; conflito de versão (duas pessoas editando) vira mensagem de negócio.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Produto atualizar(Produto produto) throws ProdutoNaoEncontradoException {
        Validador.obrigatorio(produto, "produto");
        if (produto.getId() == null) {
            throw new IllegalArgumentException(String.format(Mensagens.REGISTRO_SEM_ID, "Produto", "atualizado"));
        }
        if (!produtos.existsById(produto.getId())) {
            throw new ProdutoNaoEncontradoException(produto.getId());
        }
        try {
            return produtos.saveAndFlush(produto);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new RepositorioException(Mensagens.CONFLITO_DE_VERSAO, e);
        } catch (DataIntegrityViolationException e) {
            throw new RepositorioException(String.format(Mensagens.FALHA_AO_GRAVAR, "o produto"), e);
        }
    }

    /**
     * Substitui os dados editáveis de um produto (PUT da API). O código nunca muda. As regras de nome,
     * preço e estoque continuam nos setters do domínio (Aula 09); o nome não pode repetir o de outro produto.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Produto substituir(Long id, String nome, String descricao, BigDecimal preco, int quantidade)
            throws ProdutoNaoEncontradoException, ProdutoDuplicadoException {
        Produto produto = buscar(id);
        Validador.textoObrigatorio(nome, "nome");
        Produto outro = produtos.findByNome(nome.trim()).orElse(null);
        if (outro != null && !outro.getId().equals(id)) {
            throw new ProdutoDuplicadoException(produto.getCodigo(), nome.trim());
        }
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setPreco(preco);
        produto.setQuantidadeEmEstoque(quantidade);
        return atualizar(produto);
    }

    /** Atualização parcial: altera só o estoque (com @DynamicUpdate, o UPDATE só leva essa coluna). */
    @Transactional(rollbackFor = ECommerceException.class)
    public Produto ajustarEstoque(Long id, int novaQuantidade) throws ProdutoNaoEncontradoException {
        Validador.obrigatorio(id, "id do produto");
        Produto produto = produtos.findById(id).orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        produto.setQuantidadeEmEstoque(novaQuantidade);
        return produtos.saveAndFlush(produto);
    }

    /** Soft delete: o produto sai de linha mas a linha continua no banco, marcada. */
    @Transactional(rollbackFor = ECommerceException.class)
    public Produto inativar(Long id) throws ProdutoNaoEncontradoException {
        return alterarAtivo(id, false);
    }

    @Transactional(rollbackFor = ECommerceException.class)
    public Produto reativar(Long id) throws ProdutoNaoEncontradoException {
        return alterarAtivo(id, true);
    }

    private Produto alterarAtivo(Long id, boolean ativo) throws ProdutoNaoEncontradoException {
        Validador.obrigatorio(id, "id do produto");
        Produto produto = produtos.findById(id).orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        produto.setAtivo(ativo);
        return produtos.saveAndFlush(produto);
    }

    /** Exclusão física, só para produto que nunca foi vendido. Os demais: use {@link #inativar(Long)}. */
    @Transactional(rollbackFor = ECommerceException.class)
    public void excluir(Long id) throws ProdutoNaoEncontradoException {
        Validador.obrigatorio(id, "id do produto");
        Produto produto = produtos.findById(id).orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        if (itens.existsByProdutoId(id)) {
            throw new IllegalStateException(String.format(Mensagens.PRODUTO_EM_PEDIDOS, id));
        }
        try {
            produtos.delete(produto);
            produtos.flush();
        } catch (DataIntegrityViolationException e) {
            // segunda linha de defesa: a chave estrangeira do banco recusou
            throw new RepositorioException(String.format(Mensagens.PRODUTO_EM_PEDIDOS, id), e);
        }
    }
}
