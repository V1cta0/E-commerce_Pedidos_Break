package com.senai.ecommercepedidosbreak.controlador;

import com.senai.ecommercepedidosbreak.dto.ItemPedidoRequest;
import com.senai.ecommercepedidosbreak.dto.PagamentoRequest;
import com.senai.ecommercepedidosbreak.dto.PagamentoResponse;
import com.senai.ecommercepedidosbreak.dto.PedidoRequest;
import com.senai.ecommercepedidosbreak.dto.PedidoResponse;
import com.senai.ecommercepedidosbreak.dto.PedidoSituacaoRequest;
import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.excecao.PedidoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.servico.PedidoServico;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * O pedido é identificado pelo número (ex.: PED-2026-00001), como já faz o serviço.
 * Pagar é um sub-recurso: POST /pedidos/{numero}/pagamento cria o pagamento do pedido.
 */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoServico servico;

    public PedidoController(PedidoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) Long clienteId,
                                       @RequestParam(required = false) SituacaoPedido situacao) {
        return servico.listar(clienteId, situacao).stream().map(PedidoResponse::de).toList();
    }

    @GetMapping("/{numero}")
    public PedidoResponse buscar(@PathVariable String numero) throws PedidoNaoEncontradoException {
        return PedidoResponse.de(servico.buscar(numero));
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@RequestBody @Valid PedidoRequest req, UriComponentsBuilder uriBuilder)
            throws ClienteNaoEncontradoException, ProdutoNaoEncontradoException, EstoqueInsuficienteException {
        Pedido criado = servico.criar(req.documentoCliente(), req.paraItensSolicitados());
        URI endereco = uriBuilder.path("/pedidos/{numero}").buildAndExpand(criado.getNumero()).toUri();
        return ResponseEntity.created(endereco).body(PedidoResponse.de(criado)); // 201 + Location
    }

    /** O item nasce dentro do pedido: o Location aponta o pedido atualizado, que é o que se devolve no corpo. */
    @PostMapping("/{numero}/itens")
    public ResponseEntity<PedidoResponse> adicionarItem(@PathVariable String numero,
                                                        @RequestBody @Valid ItemPedidoRequest req,
                                                        UriComponentsBuilder uriBuilder)
            throws PedidoNaoEncontradoException, ProdutoNaoEncontradoException, EstoqueInsuficienteException {
        Pedido pedido = servico.adicionarItem(numero, req.produtoId(), req.quantidade());
        URI endereco = uriBuilder.path("/pedidos/{numero}").buildAndExpand(pedido.getNumero()).toUri();
        return ResponseEntity.created(endereco).body(PedidoResponse.de(pedido)); // 201 + Location
    }

    @PostMapping("/{numero}/pagamento")
    public ResponseEntity<PagamentoResponse> pagar(@PathVariable String numero,
                                                   @RequestBody @Valid PagamentoRequest req,
                                                   UriComponentsBuilder uriBuilder)
            throws PedidoNaoEncontradoException, PagamentoRecusadoException {
        Pedido pago = servico.pagar(numero, req.paraDominio());
        URI endereco = uriBuilder.path("/pedidos/{numero}/pagamento").buildAndExpand(pago.getNumero()).toUri();
        return ResponseEntity.created(endereco).body(PagamentoResponse.de(pago)); // 201 + Location
    }

    @GetMapping("/{numero}/pagamento")
    public PagamentoResponse buscarPagamento(@PathVariable String numero)
            throws PedidoNaoEncontradoException, PagamentoNaoEncontradoException {
        return PagamentoResponse.de(servico.buscarPago(numero));
    }

    /** Envia (ENVIADO) ou cancela (CANCELADO) o pedido. */
    @PatchMapping("/{numero}")
    public PedidoResponse alterarSituacao(@PathVariable String numero, @RequestBody @Valid PedidoSituacaoRequest req)
            throws PedidoNaoEncontradoException {
        return PedidoResponse.de(servico.alterarSituacao(numero, req.situacao()));
    }

    @DeleteMapping("/{numero}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void excluir(@PathVariable String numero) throws PedidoNaoEncontradoException {
        servico.excluir(numero);
    }
}
