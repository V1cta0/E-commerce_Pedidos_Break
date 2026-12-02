package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ClienteDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ECommerceException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Endereco;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.util.Validador;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras do cliente. Não conhece SQL nem HTTP: pede ao repositório e é a fronteira transacional.
 * Política de exclusão do cliente: RESTRICT (histórico de vendas não pode desaparecer).
 */
@Service
public class ClienteServico {

    private final ClienteRepository clientes;
    private final PedidoRepository pedidos;

    public ClienteServico(ClienteRepository clientes, PedidoRepository pedidos) {
        this.clientes = clientes;
        this.pedidos = pedidos;
    }

    @Transactional
    public Cliente cadastrar(String nome, String documento, String email, String telefone) {
        return cadastrar(nome, documento, email, telefone, null);
    }

    /** Cadastro com endereço de entrega opcional (a API envia o endereço junto com o cliente). */
    @Transactional
    public Cliente cadastrar(String nome, String documento, String email, String telefone, Endereco endereco) {
        String chave = Validador.documento(documento);
        if (clientes.existsByDocumento(chave)) {
            throw new ClienteDuplicadoException(String.format(Mensagens.CLIENTE_DUPLICADO, documento));
        }
        Cliente cliente = new Cliente(nome, chave, email, telefone);
        cliente.setEndereco(endereco);
        if (clientes.existsByEmail(cliente.getEmail())) {
            throw new ClienteDuplicadoException(String.format(Mensagens.CLIENTE_EMAIL_DUPLICADO, cliente.getEmail()));
        }
        return clientes.save(cliente);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorDocumento(String documento) throws ClienteNaoEncontradoException {
        String chave = Validador.documento(documento);
        return clientes.findByDocumento(chave)
                .orElseThrow(() -> new ClienteNaoEncontradoException(documento));
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) throws ClienteNaoEncontradoException {
        Validador.obrigatorio(id, "id do cliente");
        return clientes.findById(id).orElseThrow(() -> new ClienteNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clientes.findAll();
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarPorNome(String trecho) {
        return clientes.findByNomeContainingIgnoreCase(Validador.textoObrigatorio(trecho, "trecho do nome"));
    }

    /**
     * Atualiza um cliente que já existe. Três cuidados da Aula 13: id validado antes de alterar, registro
     * inexistente tratado (nunca finge que gravou) e conflito de versão traduzido.
     */
    @Transactional(rollbackFor = ECommerceException.class)
    public Cliente atualizar(Cliente cliente) throws ClienteNaoEncontradoException {
        Validador.obrigatorio(cliente, "cliente");
        if (cliente.getId() == null) {
            throw new IllegalArgumentException(String.format(Mensagens.REGISTRO_SEM_ID, "Cliente", "atualizado"));
        }
        if (!clientes.existsById(cliente.getId())) {
            throw new ClienteNaoEncontradoException(cliente.getId());
        }
        clientes.findByEmail(cliente.getEmail()).ifPresent(outro -> {
            if (!outro.getId().equals(cliente.getId())) {
                throw new ClienteDuplicadoException(String.format(Mensagens.CLIENTE_EMAIL_DUPLICADO, cliente.getEmail()));
            }
        });
        try {
            return clientes.saveAndFlush(cliente);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new RepositorioException(Mensagens.CONFLITO_DE_VERSAO, e);
        } catch (DataIntegrityViolationException e) {
            throw new RepositorioException(String.format(Mensagens.FALHA_AO_GRAVAR, "o cliente"), e);
        }
    }

    /** Substitui os dados editáveis do cliente (PUT da API). O documento não muda: é a identidade fiscal. */
    @Transactional(rollbackFor = ECommerceException.class)
    public Cliente substituir(Long id, String nome, String email, String telefone, Endereco endereco)
            throws ClienteNaoEncontradoException {
        Cliente cliente = buscarPorId(id);
        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setTelefone(telefone);
        cliente.setEndereco(endereco);
        return atualizar(cliente);
    }

    /** RESTRICT: cliente com pedidos não é excluído. A mensagem fala a língua do negócio, sem citar constraint. */
    @Transactional(rollbackFor = ECommerceException.class)
    public void remover(Long id) throws ClienteNaoEncontradoException {
        Validador.obrigatorio(id, "id do cliente");
        Cliente cliente = clientes.findById(id).orElseThrow(() -> new ClienteNaoEncontradoException(id));
        if (pedidos.existsByClienteId(id)) {
            throw new IllegalStateException(String.format(Mensagens.CLIENTE_COM_PEDIDOS, id));
        }
        try {
            clientes.delete(cliente);
            clientes.flush();
        } catch (DataIntegrityViolationException e) {
            // segunda linha de defesa: a chave estrangeira do banco recusou
            throw new RepositorioException(String.format(Mensagens.CLIENTE_COM_PEDIDOS, id), e);
        }
    }
}
