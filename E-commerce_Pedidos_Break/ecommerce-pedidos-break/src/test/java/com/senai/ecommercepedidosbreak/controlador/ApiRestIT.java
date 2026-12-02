package com.senai.ecommercepedidosbreak.controlador;

import com.jayway.jsonpath.JsonPath;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.ItemPedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração da API (Aula 15): sobe o contexto inteiro com o H2 da suíte e chama os endpoints pelo
 * MockMvc, conferindo o que o cliente de API veria: verbo, status, Location e o corpo de erro padronizado.
 * Como nos outros ITs, o banco é limpo antes e depois de cada teste (sem @Transactional, para ver o commit real).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiRestIT {

    private static final String PRODUTO = """
            {"codigo":"NOT-001","nome":"Notebook","descricao":"14 polegadas","preco":3000.00,"quantidadeEmEstoque":5}""";
    private static final String CLIENTE = """
            {"nome":"Ana Souza","documento":"123.456.789-00","email":"ana@email.com","telefone":"(16) 99999-1234",
             "endereco":{"logradouro":"Rua das Flores","numero":"10","cidade":"São Carlos","uf":"SP","cep":"13560-000"}}""";
    private static final String CPF_DA_ANA = "123.456.789-00";

    @Autowired
    MockMvc mvc;
    @Autowired
    ClienteRepository clienteRepo;
    @Autowired
    ProdutoRepository produtoRepo;
    @Autowired
    PedidoRepository pedidoRepo;
    @Autowired
    ItemPedidoRepository itemRepo;

    private void limparBanco() {
        pedidoRepo.deleteAll();
        itemRepo.deleteAll();
        produtoRepo.deleteAll();
        clienteRepo.deleteAll();
    }

    @BeforeEach
    void antes() {
        limparBanco();
    }

    @AfterEach
    void depois() {
        limparBanco();
    }

    // ---------- apoio ----------

    private long criarProduto() throws Exception {
        MvcResult r = mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(PRODUTO))
                .andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private void criarCliente() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isCreated());
    }

    private String criarPedido(long produtoId, int quantidade) throws Exception {
        String corpo = "{\"documentoCliente\":\"" + CPF_DA_ANA + "\",\"itens\":[{\"produtoId\":" + produtoId
                + ",\"quantidade\":" + quantidade + "}]}";
        MvcResult r = mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn();
        return JsonPath.read(r.getResponse().getContentAsString(), "$.numero");
    }

    // ---------- produtos ----------

    @Test
    @DisplayName("POST /produtos devolve 201 com Location e o DTO de saída")
    void criarProdutoDevolve201ComLocation() throws Exception {
        MvcResult r = mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(PRODUTO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.estoque").value(5))
                .andExpect(jsonPath("$.versao").doesNotExist())
                .andReturn();
        long id = ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
        assertEquals("http://localhost/produtos/" + id, r.getResponse().getHeader("Location"));
    }

    @Test
    @DisplayName("POST /produtos com preço negativo devolve 400 listando o campo com problema")
    void produtoComPrecoNegativoDevolve400() throws Exception {
        String invalido = PRODUTO.replace("3000.00", "-1");
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.caminho").value("/produtos"))
                .andExpect(jsonPath("$.instante").exists())
                .andExpect(jsonPath("$.campos[0].campo").value("preco"))
                .andExpect(jsonPath("$.campos[0].mensagem").value("Preço deve ser positivo"));
    }

    @Test
    @DisplayName("POST /produtos com JSON quebrado devolve 400 no formato padrão")
    void jsonMalformadoDevolve400() throws Exception {
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content("{ nome: "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.caminho").value("/produtos"));
    }

    @Test
    @DisplayName("GET /produtos/{id} inexistente devolve 404 no formato padrão")
    void produtoInexistenteDevolve404() throws Exception {
        mvc.perform(get("/produtos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Não encontrado"))
                .andExpect(jsonPath("$.caminho").value("/produtos/999999"));
    }

    @Test
    @DisplayName("GET /produtos/{id} com id que não é número devolve 400, não 500")
    void idNaoNumericoDevolve400() throws Exception {
        mvc.perform(get("/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /produtos repetido devolve 409")
    void produtoDuplicadoDevolve409() throws Exception {
        criarProduto();
        mvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(PRODUTO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Conflito"));
    }

    @Test
    @DisplayName("GET /produtos lista e filtra por nome; PUT substitui; PATCH inativa")
    void listarSubstituirEInativar() throws Exception {
        long id = criarProduto();

        mvc.perform(get("/produtos")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/produtos").param("nome", "note")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/produtos").param("nome", "geladeira")).andExpect(jsonPath("$", hasSize(0)));

        String novo = "{\"nome\":\"Notebook Pro\",\"descricao\":\"16 polegadas\",\"preco\":4500.00,\"quantidadeEmEstoque\":3}";
        mvc.perform(put("/produtos/" + id).contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook Pro"))
                .andExpect(jsonPath("$.codigo").value("NOT-001"))
                .andExpect(jsonPath("$.estoque").value(3));
        mvc.perform(put("/produtos/999999").contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isNotFound());

        mvc.perform(patch("/produtos/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"ativo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
        mvc.perform(get("/produtos").param("somenteAtivos", "true")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("DELETE /produtos/{id} devolve 204 sem corpo; repetir devolve 404")
    void removerProdutoDevolve204() throws Exception {
        long id = criarProduto();
        mvc.perform(delete("/produtos/" + id)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(delete("/produtos/" + id)).andExpect(status().isNotFound());
    }

    // ---------- clientes ----------

    @Test
    @DisplayName("POST /clientes devolve 201 com Location; GET, PUT e DELETE seguem o mesmo endereço")
    void ciclo_do_cliente() throws Exception {
        MvcResult r = mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.endereco.cidade").value("São Carlos"))
                .andExpect(jsonPath("$.versao").doesNotExist())
                .andReturn();
        long id = ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
        assertEquals("http://localhost/clientes/" + id, r.getResponse().getHeader("Location"));

        mvc.perform(get("/clientes/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Ana Souza"));
        mvc.perform(get("/clientes").param("nome", "ana")).andExpect(jsonPath("$", hasSize(1)));

        String novo = "{\"nome\":\"Ana Souza Lima\",\"email\":\"ana.lima@email.com\",\"telefone\":\"(16) 98888-0000\"}";
        mvc.perform(put("/clientes/" + id).contentType(MediaType.APPLICATION_JSON).content(novo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Souza Lima"))
                .andExpect(jsonPath("$.documento").value("12345678900"));

        mvc.perform(delete("/clientes/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/clientes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Cliente com documento repetido devolve 409; e-mail inválido devolve 400 com o campo")
    void clienteDuplicadoEInvalido() throws Exception {
        criarCliente();
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(CLIENTE))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Conflito"));

        String invalido = CLIENTE.replace("ana@email.com", "isso-nao-e-email");
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("email"));
    }

    // ---------- pedidos ----------

    @Test
    @DisplayName("Fluxo do pedido: 201 ao criar, 409 sem estoque, 404 sem pagamento, 201 ao pagar, 409 ao pagar de novo")
    void fluxoDoPedido() throws Exception {
        long produtoId = criarProduto();
        criarCliente();

        String corpo = "{\"documentoCliente\":\"" + CPF_DA_ANA + "\",\"itens\":[{\"produtoId\":" + produtoId
                + ",\"quantidade\":2}]}";
        MvcResult criado = mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("ABERTO"))
                .andExpect(jsonPath("$.total").value(6000.0))
                .andExpect(jsonPath("$.cliente.nome").value("Ana Souza"))
                .andExpect(jsonPath("$.itens[0].produto").value("Notebook"))
                .andReturn();
        String numero = JsonPath.read(criado.getResponse().getContentAsString(), "$.numero");
        assertEquals("http://localhost/pedidos/" + numero, criado.getResponse().getHeader("Location"));

        mvc.perform(get("/pedidos/" + numero)).andExpect(status().isOk()).andExpect(jsonPath("$.numero").value(numero));
        mvc.perform(get("/pedidos").param("situacao", "ABERTO")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/pedidos")).andExpect(jsonPath("$", hasSize(1)));

        // sobraram 3 unidades: pedir 50 é um conflito com o estado do estoque
        mvc.perform(post("/pedidos/" + numero + "/itens").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":" + produtoId + ",\"quantidade\":50}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.caminho").value("/pedidos/" + numero + "/itens"));
        mvc.perform(post("/pedidos/" + numero + "/itens").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":" + produtoId + ",\"quantidade\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(9000.0));

        // pagamento é sub-recurso: antes de pagar, não existe
        mvc.perform(get("/pedidos/" + numero + "/pagamento")).andExpect(status().isNotFound());

        String pix = "{\"tipo\":\"PIX\",\"valor\":9000.00,\"chavePix\":\"ana@email.com\"}";
        MvcResult pago = mvc.perform(post("/pedidos/" + numero + "/pagamento")
                        .contentType(MediaType.APPLICATION_JSON).content(pix))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.forma").value("Pix"))
                .andExpect(jsonPath("$.situacaoDoPedido").value("PAGO"))
                .andReturn();
        assertEquals("http://localhost/pedidos/" + numero + "/pagamento", pago.getResponse().getHeader("Location"));

        mvc.perform(get("/pedidos/" + numero + "/pagamento")).andExpect(status().isOk());
        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON).content(pix))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Pedido: cliente ou produto inexistente devolve 404; sem itens devolve 400")
    void pedidoComReferenciasInvalidas() throws Exception {
        long produtoId = criarProduto();

        String semCliente = "{\"documentoCliente\":\"987.654.321-00\",\"itens\":[{\"produtoId\":" + produtoId
                + ",\"quantidade\":1}]}";
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(semCliente))
                .andExpect(status().isNotFound());

        criarCliente();
        String semProduto = "{\"documentoCliente\":\"" + CPF_DA_ANA + "\",\"itens\":[{\"produtoId\":999999,\"quantidade\":1}]}";
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(semProduto))
                .andExpect(status().isNotFound());

        String semItens = "{\"documentoCliente\":\"" + CPF_DA_ANA + "\",\"itens\":[]}";
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(semItens))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("itens"));

        mvc.perform(get("/pedidos/PED-0000-00000")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Pagamento recusado pela operadora devolve 422; operadora fora do ar devolve 502; dado faltando, 400")
    void pagamentoRecusado() throws Exception {
        long produtoId = criarProduto();
        criarCliente();
        String numero = criarPedido(produtoId, 1);
        String base = "{\"tipo\":\"CARTAO\",\"valor\":3000.00,\"bandeira\":\"Visa\",\"parcelas\":1,\"numeroCartao\":";

        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON)
                        .content(base + "\"**** 0000\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON)
                        .content(base + "\"**** 9999\"}"))
                .andExpect(status().isBadGateway());
        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"PIX\",\"valor\":3000.00}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"PIX\",\"valor\":10.00,\"chavePix\":\"ana@email.com\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH cancela o pedido; DELETE de pedido pago devolve 409; cliente com pedido não é excluído (409)")
    void cancelarEExcluir() throws Exception {
        long produtoId = criarProduto();
        criarCliente();
        String numero = criarPedido(produtoId, 1);
        mvc.perform(post("/pedidos/" + numero + "/pagamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"PIX\",\"valor\":3000.00,\"chavePix\":\"ana@email.com\"}"))
                .andExpect(status().isCreated());

        mvc.perform(delete("/pedidos/" + numero)).andExpect(status().isConflict());
        Long clienteId = clienteRepo.findAll().get(0).getId();
        mvc.perform(delete("/clientes/" + clienteId)).andExpect(status().isConflict());

        mvc.perform(patch("/pedidos/" + numero).contentType(MediaType.APPLICATION_JSON).content("{\"situacao\":\"PAGO\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/pedidos/" + numero).contentType(MediaType.APPLICATION_JSON).content("{\"situacao\":\"CANCELADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("CANCELADO"));
        mvc.perform(delete("/pedidos/" + numero)).andExpect(status().isNoContent());
        mvc.perform(get("/pedidos/" + numero)).andExpect(status().isNotFound());
    }

    // ---------- erros do próprio Spring, no mesmo formato ----------

    @Test
    @DisplayName("Endereço inexistente devolve 404 e método não permitido devolve 405, ambos no formato padrão")
    void errosDoFramework() throws Exception {
        mvc.perform(get("/nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.caminho").value("/nao-existe"));
        mvc.perform(delete("/produtos"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }
}
