package com.senai.ecommercepedidosbreak.app;

import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ECommerceException;
import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.ImportacaoException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Endereco;
import com.senai.ecommercepedidosbreak.modelo.Funcionario;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Boleto;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import com.senai.ecommercepedidosbreak.servico.ImportadorDeProdutos;
import com.senai.ecommercepedidosbreak.servico.ImportadorDeProdutos.ResultadoImportacao;
import com.senai.ecommercepedidosbreak.util.PedidoUtils;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Aplicacao {

    @FunctionalInterface
    private interface Cenario {
        void executar() throws ECommerceException;
    }

    /**
     * Cadastro de clientes em memória, só para esta demonstração em console (Aula 09).
     * O cadastro de verdade, com banco de dados, é o ClienteServico (Spring Data JPA).
     */
    private static class ClientesEmMemoria {

        private final Map<String, Cliente> clientesPorDocumento = new LinkedHashMap<>();

        Cliente cadastrar(String nome, String documento, String email, String telefone) {
            String chave = Validador.documento(documento);
            if (clientesPorDocumento.containsKey(chave)) {
                throw new IllegalArgumentException(String.format(Mensagens.CLIENTE_DUPLICADO, documento));
            }
            Cliente cliente = new Cliente(nome, chave, email, telefone);
            clientesPorDocumento.put(chave, cliente);
            return cliente;
        }

        Cliente buscarPorDocumento(String documento) throws ClienteNaoEncontradoException {
            Cliente cliente = clientesPorDocumento.get(Validador.documento(documento));
            if (cliente == null) {
                throw new ClienteNaoEncontradoException(documento);
            }
            return cliente;
        }
    }

    private static int total = 0;
    private static int passaram = 0;
    private static int falharam = 0;

    public static void main(String[] args) {
        try {
            executarCenarios();
        } catch (RuntimeException e) {
            
            System.out.println("Ocorreu um erro inesperado. Tente novamente ou fale com o suporte.");
            System.err.println("Detalhe técnico: " + e);
        }
    }

    private static void executarCenarios() {
        Produto teclado = new Produto("TEC-001", "Teclado mecânico", "Teclado ABNT2", new BigDecimal("350.00"), 10);
        Produto mouse = new Produto("MOU-001", "Mouse sem fio", new BigDecimal("120.00"), 20);
        Produto fone = new Produto("FON-001", "Fone de ouvido", new BigDecimal("89.90"), 3);
        Produto monitor = new Produto("MON-001", "Monitor antigo", new BigDecimal("500.00"), 5);
        monitor.setAtivo(false);

        ClientesEmMemoria clientes = new ClientesEmMemoria();
        Cliente ana = clientes.cadastrar(PedidoUtils.normalizarNome("  ana  paula souza "),
                "123.456.789-00", "ana@email.com", "(16) 99999-1234");

        Pedido pedido = new Pedido(PedidoUtils.gerarNumeroDoPedido(2026), ana);
        Pedido pedidoLimite = new Pedido(PedidoUtils.gerarNumeroDoPedido(2026), ana);

        secao("FLUXO DE CADASTRO");
        executar("C01", "Caminho feliz: cadastro válido de cliente, endereço e funcionário", null, () -> {
            Cliente bruno = clientes.cadastrar("Bruno Alves", "987.654.321-00", "bruno@email.com", null);
            bruno.setEndereco(new Endereco("Rua das Flores", "123", "Ji-Paraná", "ro", "76900-000"));
            Funcionario carlos = new Funcionario("Carlos Lima", "98765432100", "F-042", "Atendente");
            if (clientes.buscarPorDocumento("98765432100") != bruno
                    || !"RO".equals(bruno.getEndereco().getUf())) {
                throw new IllegalStateException("O cadastro válido não foi aceito corretamente.");
            }
            System.out.println("      " + bruno + " | " + carlos.getResumo());
        });
        executar("C02", "Produto com preço negativo", IllegalArgumentException.class,
                () -> new Produto("TEC-002", "Teclado básico", new BigDecimal("-10.00"), 5));
        executar("C03", "Produto com estoque negativo", IllegalArgumentException.class,
                () -> teclado.setQuantidadeEmEstoque(-1));
        executar("C04", "Produto com nome em branco", IllegalArgumentException.class,
                () -> teclado.setNome("   "));
        executar("C05", "Produto sem código", IllegalArgumentException.class,
                () -> new Produto("  ", "Sem código", new BigDecimal("10.00"), 1));
        executar("C06", "Cliente com e-mail sem arroba", IllegalArgumentException.class,
                () -> ana.setEmail("ana-email.com"));
        executar("C07", "Cliente com nome em branco", IllegalArgumentException.class,
                () -> ana.setNome("   "));
        executar("C08", "Cliente com documento de tamanho inválido", IllegalArgumentException.class,
                () -> new Cliente("João Silva", "123", "joao@email.com"));
        executar("C09", "Cliente com telefone inválido", IllegalArgumentException.class,
                () -> ana.setTelefone("123"));
        executar("C10", "Endereço com UF inválida", IllegalArgumentException.class,
                () -> new Endereco("Rua das Flores", "123", "Ji-Paraná", "RON", "76900-000"));
        executar("C11", "Funcionário sem cargo", IllegalArgumentException.class,
                () -> new Funcionario("Carlos Lima", "11122233344", "F-043", "  "));
        executar("C12", "Cadastro de cliente com documento repetido", IllegalArgumentException.class,
                () -> clientes.cadastrar("Ana Paula Souza", "12345678900", "ana2@email.com", null));
        executar("C13", "Cliente não encontrado pelo documento", ClienteNaoEncontradoException.class,
                () -> clientes.buscarPorDocumento("999.999.999-99"));
        executar("C14", "Busca de cliente com documento em formato inválido", IllegalArgumentException.class,
                () -> clientes.buscarPorDocumento("abc"));

        secao("FLUXO DE PEDIDO");
        executar("P01", "Caminho feliz: adicionar itens com estoque disponível", null, () -> {
            pedido.adicionarItem(teclado, 2);
            pedido.adicionarItem(mouse, 1);
            if (teclado.getQuantidadeEmEstoque() != 8 || mouse.getQuantidadeEmEstoque() != 19
                    || pedido.calcularValorTotal().compareTo(new BigDecimal("820.00")) != 0) {
                throw new IllegalStateException("Estoque ou total do pedido incorretos após adicionar itens.");
            }
            System.out.println("      " + pedido);
        });
        executar("P02", "Item com quantidade zero", IllegalArgumentException.class,
                () -> pedido.adicionarItem(mouse, 0));
        executar("P03", "Item com quantidade negativa", IllegalArgumentException.class,
                () -> pedido.adicionarItem(mouse, -2));
        executar("P04", "Item com quantidade maior que o estoque", EstoqueInsuficienteException.class,
                () -> pedido.adicionarItem(fone, 5));
        executar("P05", "Caminho feliz: após as recusas, estoque e pedido continuam intactos", null, () -> {
            if (fone.getQuantidadeEmEstoque() != 3 || mouse.getQuantidadeEmEstoque() != 19
                    || pedido.getItens().size() != 2) {
                throw new IllegalStateException("Uma recusa alterou o estoque ou os itens do pedido.");
            }
        });
        executar("P06", "Produto inativo (descontinuado)", EstoqueInsuficienteException.class,
                () -> pedido.adicionarItem(monitor, 1));
        executar("P07", "Produto nulo", IllegalArgumentException.class,
                () -> pedido.adicionarItem(null, 1));
        executar("P08", "Pedido sem cliente", IllegalArgumentException.class,
                () -> new Pedido("PED-2026-00001", null));
        executar("P09", "Pedido com número em branco", IllegalArgumentException.class,
                () -> new Pedido("  ", ana));
        executar("P10", "Caminho feliz: comprar exatamente o que resta em estoque (3 unidades)", null, () -> {
            pedidoLimite.adicionarItem(fone, 3);
            if (fone.getQuantidadeEmEstoque() != 0) {
                throw new IllegalStateException("O estoque deveria ter zerado.");
            }
        });
        executar("P11", "Produto esgotado: pedir 1 unidade", EstoqueInsuficienteException.class,
                () -> pedidoLimite.adicionarItem(fone, 1));

        secao("FLUXO DE PAGAMENTO");
        executar("G01", "Pagar pedido sem itens (carrinho vazio)", IllegalStateException.class,
                () -> new Pedido("PED-2026-00002", ana)
                        .pagar(new Pix(new BigDecimal("10.00"), "ana@email.com")));
        executar("G02", "Pagar sem informar a forma de pagamento", IllegalArgumentException.class,
                () -> pedido.pagar(null));
        executar("G03", "Valor do pagamento diferente do total do pedido", IllegalArgumentException.class,
                () -> pedido.pagar(new Pix(new BigDecimal("150.00"), "ana@email.com")));
        executar("G04", "Pagamento com valor zero", IllegalArgumentException.class,
                () -> new Pix(BigDecimal.ZERO, "ana@email.com"));
        executar("G05", "Pix com chave em branco", IllegalArgumentException.class,
                () -> new Pix(new BigDecimal("820.00"), "   "));
        executar("G06", "Cartão com mais de 12 parcelas", IllegalArgumentException.class,
                () -> new CartaoCredito(new BigDecimal("820.00"), "**** 1234", "Visa", 13));
        executar("G07", "Cartão com número inválido", IllegalArgumentException.class,
                () -> new CartaoCredito(new BigDecimal("820.00"), "12", "Visa", 1));
        executar("G08", "Boleto com vencimento no passado", IllegalArgumentException.class,
                () -> new Boleto(new BigDecimal("820.00"), LocalDate.now().minusDays(1)));
        executar("G09", "Cartão recusado pela operadora", PagamentoRecusadoException.class,
                () -> pedido.pagar(new CartaoCredito(pedido.calcularValorTotal(), "**** 0000", "Visa", 1)));
        executar("G10", "Operadora fora do ar (IOException traduzida, com causa)", PagamentoRecusadoException.class,
                () -> pedido.pagar(new CartaoCredito(pedido.calcularValorTotal(), "**** 9999", "Visa", 1)));
        executar("G11", "Caminho feliz: após as recusas, o pedido continua aberto para nova tentativa", null, () -> {
            if (pedido.getSituacao() != SituacaoPedido.ABERTO || pedido.getFormaPagamento() != null) {
                throw new IllegalStateException("Um pagamento recusado alterou a situação do pedido.");
            }
        });
        executar("G12", "Caminho feliz: pagar com Pix no valor exato do pedido", null, () -> {
            pedido.pagar(new Pix(pedido.calcularValorTotal(), "ana@email.com"));
            if (pedido.getSituacao() != SituacaoPedido.PAGO) {
                throw new IllegalStateException("O pedido deveria estar PAGO.");
            }
            System.out.println("      " + pedido);
        });
        executar("G13", "Pedido pago pela segunda vez", IllegalStateException.class,
                () -> pedido.pagar(new Pix(pedido.calcularValorTotal(), "ana@email.com")));
        executar("G14", "Adicionar item a um pedido já pago", IllegalStateException.class,
                () -> pedido.adicionarItem(mouse, 1));
        executar("G15", "Finalizar um pedido que ainda não foi pago", IllegalStateException.class,
                pedidoLimite::finalizar);
        executar("G16", "Caminho feliz: finalizar o pedido pago", null, () -> {
            pedido.finalizar();
            if (pedido.getSituacao() != SituacaoPedido.ENVIADO) {
                throw new IllegalStateException("O pedido deveria estar ENVIADO.");
            }
        });

        secao("IMPORTAÇÃO DE PRODUTOS (arquivo)");
        executar("I01", "Arquivo de importação inexistente", ImportacaoException.class,
                () -> new ImportadorDeProdutos().importar(Path.of("pasta-que-nao-existe", "produtos.csv")));
        executar("I02", "Caminho feliz: arquivo com linhas válidas e inválidas gera relatório", null, () -> {
            Path arquivo = criarArquivoTemporario(
                    "# codigo;nome;preco;estoque",
                    "SSD-001;SSD 1TB;399.90;12",
                    "RAM-001;Memória 16GB;abc;5",
                    "CAB-001;Cabo HDMI;-5;10",
                    "TECLADO;linha sem os campos",
                    "WEB-001;Webcam HD;249.90;7");
            ResultadoImportacao resultado = new ImportadorDeProdutos().importar(arquivo);
            resultado.erros().forEach(erro -> System.out.println("      " + erro));
            if (resultado.importados().size() != 2 || resultado.erros().size() != 3) {
                throw new IllegalStateException("Eram esperados 2 produtos importados e 3 linhas ignoradas.");
            }
        });

        secao("UTILITÁRIOS (PedidoUtils)");
        executar("U01", "Frete com peso zero", IllegalArgumentException.class,
                () -> PedidoUtils.calcularFrete(0, new BigDecimal("100.00")));
        executar("U02", "Desconto com taxa negativa", IllegalArgumentException.class,
                () -> PedidoUtils.calcularDesconto(new BigDecimal("200.00"), new BigDecimal("-5")));
        executar("U03", "Desconto com taxa acima de 100%", IllegalArgumentException.class,
                () -> PedidoUtils.calcularDesconto(new BigDecimal("200.00"), new BigDecimal("150")));
        executar("U04", "Subtotal de uma lista de itens vazia", IllegalArgumentException.class,
                () -> PedidoUtils.calcularSubtotal(List.of()));
        executar("U05", "Caminho feliz: frete, desconto e normalização de nome continuam corretos", null, () -> {
            boolean freteOk = PedidoUtils.calcularFrete(5, new BigDecimal("100.00"))
                    .compareTo(new BigDecimal("40.00")) == 0;
            boolean freteGratisOk = PedidoUtils.calcularFrete(5, new BigDecimal("500.00"))
                    .compareTo(BigDecimal.ZERO) == 0;
            boolean descontoOk = PedidoUtils.calcularDesconto(new BigDecimal("200.00"), new BigDecimal("10"))
                    .compareTo(new BigDecimal("20.00")) == 0;
            boolean nomeOk = "Ana Paula Souza".equals(PedidoUtils.normalizarNome("  ana  paula souza "));
            if (!(freteOk && freteGratisOk && descontoOk && nomeOk)) {
                throw new IllegalStateException("A validação barrou (ou alterou) um valor válido.");
            }
        });

        System.out.println();
        System.out.println("=== RESUMO ===");
        System.out.printf("Cenários executados: %d | Passaram: %d | Falharam: %d%n", total, passaram, falharam);
        System.out.println("Produtos criados: " + Produto.getTotalDeProdutosCriados()
                + " | Clientes criados: " + Cliente.getTotalDeClientesCriados());
    }

    private static void executar(String id, String descricao, Class<? extends Exception> esperada, Cenario cenario) {
        total++;
        System.out.printf("[%s] %s%n", id, descricao);
        try {
            cenario.executar();
            if (esperada == null) {
                aprovar("caminho feliz concluído sem erros");
            } else {
                reprovar("deveria ter lançado " + esperada.getSimpleName() + ", mas nada aconteceu");
            }
        } catch (ECommerceException | IllegalArgumentException | IllegalStateException e) {
            tratar(esperada, e);
        } catch (RuntimeException e) {
            System.out.println("      Mensagem ao usuário: Ocorreu um erro inesperado. Tente novamente ou fale com o suporte.");
            reprovar("exceção inesperada: " + e.getClass().getSimpleName());
        }
    }

    private static void tratar(Class<? extends Exception> esperada, Exception e) {
        System.out.println("      Mensagem ao usuário: " + e.getMessage());
        if (e.getCause() != null) {
            System.out.println("      Causa técnica preservada: " + e.getCause());
        }
        String lancada = e.getClass().getSimpleName() + (e instanceof RuntimeException ? " (unchecked)" : " (checked)");
        if (esperada == null) {
            reprovar("o caminho feliz foi barrado por " + lancada);
        } else if (esperada.isInstance(e)) {
            aprovar("lançou " + lancada);
        } else {
            reprovar("esperava " + esperada.getSimpleName() + ", mas veio " + lancada);
        }
    }

    private static void aprovar(String detalhe) {
        passaram++;
        System.out.println("      Resultado: PASSOU - " + detalhe);
    }

    private static void reprovar(String detalhe) {
        falharam++;
        System.out.println("      Resultado: FALHOU - " + detalhe);
    }

    private static void secao(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }

    private static Path criarArquivoTemporario(String... linhas) {
        try {
            Path arquivo = Files.createTempFile("produtos-", ".csv");
            arquivo.toFile().deleteOnExit();
            Files.write(arquivo, List.of(linhas));
            return arquivo;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível preparar o arquivo de teste.", e);
        }
    }
}
