package com.senai.ecommercepedidosbreak.controlador;

import com.senai.ecommercepedidosbreak.dto.ProdutoAtualizacaoRequest;
import com.senai.ecommercepedidosbreak.dto.ProdutoRequest;
import com.senai.ecommercepedidosbreak.dto.ProdutoResponse;
import com.senai.ecommercepedidosbreak.dto.ProdutoSituacaoRequest;
import com.senai.ecommercepedidosbreak.excecao.ProdutoDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.servico.ProdutoServico;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** Só recebe, delega ao serviço e devolve o DTO: nenhuma regra de negócio e nenhum try/catch aqui. */
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoServico servico;

    public ProdutoController(ProdutoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) String nome,
                                        @RequestParam(defaultValue = "false") boolean somenteAtivos) {
        return servico.listar(nome, somenteAtivos).stream().map(ProdutoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable Long id) throws ProdutoNaoEncontradoException {
        return ProdutoResponse.de(servico.buscar(id));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@RequestBody @Valid ProdutoRequest requisicao,
                                                 UriComponentsBuilder uriBuilder) throws ProdutoDuplicadoException {
        Produto salvo = servico.cadastrar(requisicao.paraDominio());
        URI endereco = uriBuilder.path("/produtos/{id}").buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(endereco).body(ProdutoResponse.de(salvo)); // 201 + Location
    }

    @PutMapping("/{id}")
    public ProdutoResponse substituir(@PathVariable Long id, @RequestBody @Valid ProdutoAtualizacaoRequest req)
            throws ProdutoNaoEncontradoException, ProdutoDuplicadoException {
        return ProdutoResponse.de(servico.substituir(id, req.nome(), req.descricao(), req.preco(),
                req.quantidadeEmEstoque()));
    }

    /** Soft delete: inativa (ou reativa) sem apagar a linha, para o produto continuar nos pedidos antigos. */
    @PatchMapping("/{id}")
    public ProdutoResponse alterarSituacao(@PathVariable Long id, @RequestBody @Valid ProdutoSituacaoRequest req)
            throws ProdutoNaoEncontradoException {
        Produto produto = req.ativo() ? servico.reativar(id) : servico.inativar(id);
        return ProdutoResponse.de(produto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void remover(@PathVariable Long id) throws ProdutoNaoEncontradoException {
        servico.excluir(id);
    }
}
