import { api } from "./api";

// Regras de negócio do pedido (as mesmas do Pedido e do PedidoServico do back-end).
// Atenção: o JSON Server não tem transação. Por isso toda validação é feita ANTES de gravar.
// Com o Spring (Aula 15) isso passa a ser garantido pelo @Transactional.

export const SITUACOES = ["ABERTO", "PAGO", "ENVIADO", "ENTREGUE", "CANCELADO"];

export function calcularTotal(itens) {
  return itens.reduce((soma, item) => soma + item.precoPraticado * item.quantidade, 0);
}

function gerarNumero(pedidos) {
  const ano = new Date().getFullYear();
  let numero;
  do {
    const sufixo = String(Math.floor(Math.random() * 100000)).padStart(5, "0");
    numero = `PED-${ano}-${sufixo}`;
  } while (pedidos.some((p) => p.numero === numero));
  return numero;
}

// itensSolicitados: [{ produtoId, quantidade }]
export async function criarPedido(clienteId, itensSolicitados) {
  if (!clienteId) throw new Error("Escolha o cliente do pedido.");
  if (itensSolicitados.length === 0) throw new Error("Informe ao menos um item para criar o pedido.");

  const [cliente, produtos, pedidos] = await Promise.all([
    api.buscar("clientes", clienteId),
    api.listar("produtos"),
    api.listar("pedidos"),
  ]);

  // Soma as quantidades se o mesmo produto foi escolhido duas vezes
  const quantidadePorProduto = {};
  for (const solicitado of itensSolicitados) {
    const quantidade = Number(solicitado.quantidade);
    if (!Number.isInteger(quantidade) || quantidade <= 0) {
      throw new Error("A quantidade de cada item deve ser um número inteiro maior que zero.");
    }
    quantidadePorProduto[solicitado.produtoId] =
      (quantidadePorProduto[solicitado.produtoId] || 0) + quantidade;
  }

  // Valida todos os itens antes de gravar qualquer coisa
  const itens = Object.entries(quantidadePorProduto).map(([id, quantidade]) => {
    const produto = produtos.find((p) => p.id === Number(id));
    if (!produto) throw new Error("Produto não encontrado.");
    if (!produto.ativo) throw new Error(`O produto "${produto.nome}" está indisponível.`);
    if (quantidade > produto.quantidade) {
      throw new Error(
        `Estoque insuficiente para "${produto.nome}": você pediu ${quantidade}, mas restam ${produto.quantidade}.`
      );
    }
    return { produtoId: produto.id, nome: produto.nome, quantidade, precoPraticado: produto.preco };
  });

  const pedido = await api.criar("pedidos", {
    numero: gerarNumero(pedidos),
    clienteId: cliente.id,
    data: new Date().toISOString(),
    situacao: "ABERTO",
    formaPagamento: null,
    dataPagamento: null,
    itens,
  });

  // O estoque é reservado quando o item entra no pedido, não quando ele é pago.
  for (const item of itens) {
    const produto = produtos.find((p) => p.id === item.produtoId);
    await api.alterar("produtos", produto.id, { quantidade: produto.quantidade - item.quantidade });
  }
  return pedido;
}

// dadosPagamento: { chave } | { vencimento } | { numero, bandeira, parcelas }
export async function pagarPedido(pedido, forma, dadosPagamento) {
  if (pedido.situacao !== "ABERTO") {
    throw new Error(`O pedido ${pedido.numero} está ${pedido.situacao} e não pode ser pago.`);
  }
  if (pedido.itens.length === 0) throw new Error(`O pedido ${pedido.numero} não tem itens.`);

  if (forma === "Pix") {
    if (!dadosPagamento.chave || !dadosPagamento.chave.trim()) {
      throw new Error("Informe a chave Pix.");
    }
  } else if (forma === "Boleto") {
    const hoje = new Date().toISOString().slice(0, 10);
    if (!dadosPagamento.vencimento || dadosPagamento.vencimento < hoje) {
      throw new Error("O vencimento do boleto não pode ser uma data passada.");
    }
  } else if (forma === "Cartão de crédito") {
    const numero = String(dadosPagamento.numero || "").replace(/\D/g, "");
    const parcelas = Number(dadosPagamento.parcelas);
    if (numero.length < 4) throw new Error("Informe o número do cartão (pelo menos os 4 últimos dígitos).");
    if (!dadosPagamento.bandeira || !dadosPagamento.bandeira.trim()) throw new Error("Informe a bandeira.");
    if (!Number.isInteger(parcelas) || parcelas < 1 || parcelas > 12) {
      throw new Error("O número de parcelas deve ficar entre 1 e 12.");
    }
    // Mesma simulação de operadora do back-end
    const final = numero.slice(-4);
    if (final === "0000") throw new Error("Pagamento recusado: a operadora não autorizou a transação.");
    if (final === "9999") {
      throw new Error("Pagamento recusado: não foi possível contatar a operadora. Tente novamente.");
    }
  } else {
    throw new Error("Escolha uma forma de pagamento.");
  }

  return api.alterar("pedidos", pedido.id, {
    situacao: "PAGO",
    formaPagamento: forma,
    dataPagamento: new Date().toISOString(),
  });
}

export function enviarPedido(pedido) {
  if (pedido.situacao !== "PAGO") {
    throw new Error(`O pedido ${pedido.numero} está ${pedido.situacao}: só pedido pago pode ser enviado.`);
  }
  return api.alterar("pedidos", pedido.id, { situacao: "ENVIADO" });
}

async function devolverEstoque(pedido) {
  const produtos = await api.listar("produtos");
  for (const item of pedido.itens) {
    const produto = produtos.find((p) => p.id === item.produtoId);
    if (produto) {
      await api.alterar("produtos", produto.id, { quantidade: produto.quantidade + item.quantidade });
    }
  }
}

// Pedido pago não se exclui: cancela-se. O estoque reservado volta para as prateleiras.
export async function cancelarPedido(pedido) {
  if (pedido.situacao === "CANCELADO") throw new Error(`O pedido ${pedido.numero} já está cancelado.`);
  if (pedido.situacao !== "ABERTO" && pedido.situacao !== "PAGO") {
    throw new Error(`O pedido ${pedido.numero} está ${pedido.situacao} e não pode mais ser cancelado.`);
  }
  await devolverEstoque(pedido);
  return api.alterar("pedidos", pedido.id, { situacao: "CANCELADO" });
}

// Só pedido ABERTO (devolve o estoque antes) ou já CANCELADO pode ser excluído.
export async function excluirPedido(pedido) {
  if (pedido.situacao === "ABERTO") {
    await devolverEstoque(pedido);
  } else if (pedido.situacao !== "CANCELADO") {
    throw new Error(
      `O pedido ${pedido.numero} está ${pedido.situacao} e não pode ser excluído. Pedido pago não se exclui: cancele-o.`
    );
  }
  return api.excluir("pedidos", pedido.id);
}
