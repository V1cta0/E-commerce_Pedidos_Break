import { api } from "./api";

// Regras de negócio do produto (as mesmas do ProdutoServico do back-end).

function normalizar(dados) {
  return {
    codigo: dados.codigo.trim(),
    nome: dados.nome.trim(),
    descricao: (dados.descricao || "").trim(),
    preco: Number(dados.preco),
    quantidade: Number(dados.quantidade),
  };
}

function jaExiste(produtos, novo, idAtual) {
  return produtos.some(
    (p) =>
      p.id !== idAtual &&
      (p.codigo.toLowerCase() === novo.codigo.toLowerCase() ||
        p.nome.toLowerCase() === novo.nome.toLowerCase())
  );
}

export async function cadastrarProduto(dados) {
  const novo = normalizar(dados);
  const produtos = await api.listar("produtos");
  if (jaExiste(produtos, novo)) {
    throw new Error("Já existe um produto cadastrado com esse código ou nome.");
  }
  return api.criar("produtos", { ...novo, ativo: true });
}

export async function atualizarProduto(id, dados) {
  const novo = normalizar(dados);
  const produtos = await api.listar("produtos");
  if (jaExiste(produtos, novo, id)) {
    throw new Error("Já existe outro produto com esse código ou nome.");
  }
  return api.alterar("produtos", id, novo);
}

// Soft delete: o produto sai de linha, mas continua no banco para os pedidos antigos.
export function alterarSituacaoProduto(id, ativo) {
  return api.alterar("produtos", id, { ativo });
}

// RESTRICT: produto que já foi vendido não pode ser excluído.
export async function excluirProduto(id) {
  const pedidos = await api.listar("pedidos");
  const vendido = pedidos.some((pedido) => pedido.itens.some((item) => item.produtoId === id));
  if (vendido) {
    throw new Error(
      "O produto está em pedidos e não pode ser excluído. Use a inativação para tirá-lo de linha."
    );
  }
  return api.excluir("produtos", id);
}
