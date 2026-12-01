package com.senai.ecommercepedidosbreak.controlador;

import com.senai.ecommercepedidosbreak.dto.ClienteAtualizacaoRequest;
import com.senai.ecommercepedidosbreak.dto.ClienteRequest;
import com.senai.ecommercepedidosbreak.dto.ClienteResponse;
import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.servico.ClienteServico;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteServico servico;

    public ClienteController(ClienteServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(required = false) String nome) {
        List<Cliente> clientes = (nome == null || nome.isBlank()) ? servico.listarTodos() : servico.buscarPorNome(nome);
        return clientes.stream().map(ClienteResponse::de).toList();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) throws ClienteNaoEncontradoException {
        return ClienteResponse.de(servico.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody @Valid ClienteRequest req,
                                                 UriComponentsBuilder uriBuilder) {
        Cliente salvo = servico.cadastrar(req.nome(), req.documento(), req.email(), req.telefone(),
                req.enderecoParaDominio());
        URI endereco = uriBuilder.path("/clientes/{id}").buildAndExpand(salvo.getId()).toUri();
        return ResponseEntity.created(endereco).body(ClienteResponse.de(salvo)); // 201 + Location
    }

    @PutMapping("/{id}")
    public ClienteResponse substituir(@PathVariable Long id, @RequestBody @Valid ClienteAtualizacaoRequest req)
            throws ClienteNaoEncontradoException {
        return ClienteResponse.de(servico.substituir(id, req.nome(), req.email(), req.telefone(),
                req.enderecoParaDominio()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void remover(@PathVariable Long id) throws ClienteNaoEncontradoException {
        servico.remover(id);
    }
}
