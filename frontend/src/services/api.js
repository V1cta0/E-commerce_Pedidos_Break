// Único lugar que conhece o endereço do servidor.
// Hoje: JSON Server (npm run api). Quando a API REST do Spring ficar pronta (Aula 15),
// basta trocar a BASE_URL e ajustar os nomes dos caminhos aqui.
export const BASE_URL = "http://localhost:3001";

async function requisicao(caminho, opcoes = {}) {
  let resposta;
  try {
    resposta = await fetch(`${BASE_URL}${caminho}`, {
      headers: { "Content-Type": "application/json" },
      ...opcoes,
    });
  } catch (erro) {
    // fetch só rejeita quando nem chegou ao servidor (API desligada, sem rede...)
    throw new Error(
      "Não foi possível conectar à API. Confira se o servidor está rodando (npm run api)."
    );
  }

  if (!resposta.ok) {
    throw new Error(`O servidor respondeu com erro ${resposta.status}.`);
  }

  // DELETE devolve corpo vazio
  const texto = await resposta.text();
  return texto ? JSON.parse(texto) : null;
}

export const api = {
  listar: (recurso) => requisicao(`/${recurso}`),
  buscar: (recurso, id) => requisicao(`/${recurso}/${id}`),
  criar: (recurso, dados) =>
    requisicao(`/${recurso}`, { method: "POST", body: JSON.stringify(dados) }),
  atualizar: (recurso, id, dados) =>
    requisicao(`/${recurso}/${id}`, { method: "PUT", body: JSON.stringify(dados) }),
  alterar: (recurso, id, dados) =>
    requisicao(`/${recurso}/${id}`, { method: "PATCH", body: JSON.stringify(dados) }),
  excluir: (recurso, id) => requisicao(`/${recurso}/${id}`, { method: "DELETE" }),
};
