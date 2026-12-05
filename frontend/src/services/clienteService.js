import { api } from "./api";
import { apenasDigitos } from "../utils/formatadores";

// Regras de negócio do cliente (as mesmas do ClienteServico do back-end).

function normalizar(dados) {
  return {
    nome: dados.nome.trim(),
    documento: apenasDigitos(dados.documento),
    email: dados.email.trim().toLowerCase(),
    telefone: (dados.telefone || "").trim(),
    cidade: (dados.cidade || "").trim(),
    uf: (dados.uf || "").trim().toUpperCase(),
  };
}

function validarDuplicidade(clientes, novo, idAtual) {
  if (clientes.some((c) => c.id !== idAtual && c.documento === novo.documento)) {
    throw new Error("Já existe um cliente cadastrado com esse CPF/CNPJ.");
  }
  if (clientes.some((c) => c.id !== idAtual && c.email.toLowerCase() === novo.email)) {
    throw new Error("Já existe um cliente cadastrado com esse e-mail.");
  }
}

export async function cadastrarCliente(dados) {
  const novo = normalizar(dados);
  validarDuplicidade(await api.listar("clientes"), novo);
  return api.criar("clientes", novo);
}

export async function atualizarCliente(id, dados) {
  const novo = normalizar(dados);
  validarDuplicidade(await api.listar("clientes"), novo, id);
  return api.alterar("clientes", id, novo);
}

// RESTRICT: o histórico de vendas não pode desaparecer junto com o cadastro.
export async function excluirCliente(id) {
  const pedidos = await api.listar("pedidos");
  if (pedidos.some((pedido) => pedido.clienteId === id)) {
    throw new Error(
      "O cliente tem pedidos e não pode ser excluído: o histórico de vendas precisa ser preservado."
    );
  }
  return api.excluir("clientes", id);
}
