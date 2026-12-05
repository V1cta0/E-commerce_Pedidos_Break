# Front-end — E-commerce Pedidos Break

Interface web do sistema de pedidos, feita com **React (Vite)** e **Bootstrap (React-Bootstrap)**.

## Como rodar

Pré-requisito: Node.js 18 ou superior.

```bash
cd frontend
npm install

# terminal 1: servidor de dados (JSON Server, porta 3001)
npm run api

# terminal 2: aplicação (Vite, porta 5173)
npm run dev
```

Abra http://localhost:5173. Os dados de exemplo ficam em `db.json` (produtos, clientes e pedidos).
Se a API estiver desligada, as telas avisam e oferecem "Tentar novamente".

## O que a aplicação faz

| Tela | Funcionalidades |
|---|---|
| **Painel** | Indicadores (produtos, clientes, pedidos em aberto, faturamento), últimos pedidos e produtos com estoque baixo |
| **Produtos** | Listar, buscar, cadastrar, editar, inativar/reativar (soft delete) e excluir |
| **Clientes** | Listar, buscar, cadastrar, editar e excluir, com validação de CPF/CNPJ e e-mail |
| **Pedidos** | Criar pedido com vários itens, pagar (Pix, boleto ou cartão), enviar, cancelar e excluir; filtro por situação |

### Regras de negócio (as mesmas do back-end em Java)

- O estoque é **reservado** quando o item entra no pedido; cancelar (ou excluir pedido aberto) devolve as unidades.
- Pagamento recusado não altera o pedido. Na simulação, cartão terminado em `0000` é recusado e em `9999` a operadora fica fora do ar.
- **Pedido pago não se exclui: cancela-se.**
- **Cliente com pedidos** e **produto já vendido** não podem ser excluídos (RESTRICT). Produto vendido é inativado.
- O preço do item fica congelado no pedido (preço praticado).
- Código/nome de produto e CPF/e-mail de cliente não podem repetir.

## Estrutura

```
frontend/
├── db.json                  # dados de exemplo (JSON Server)
├── index.html
├── vite.config.js
└── src/
    ├── main.jsx             # ponto de entrada (importa o CSS do Bootstrap)
    ├── App.jsx              # menu + página atual (renderização condicional)
    ├── App.css              # pequenos ajustes visuais
    ├── pages/               # uma tela por arquivo: Dashboard, Produtos, Clientes, Pedidos
    ├── components/          # peças reutilizáveis: NavBar, formulários, modais, avisos
    ├── hooks/useFetch.js    # hook que busca uma lista e devolve { dados, carregando, erro, recarregar }
    ├── services/            # comunicação com o servidor e regras de negócio
    │   ├── api.js           # único lugar com a URL do servidor (fetch)
    │   ├── produtoService.js
    │   ├── clienteService.js
    │   └── pedidoService.js
    └── utils/               # formatadores (moeda, data, CPF) e validações
```

Conceitos usados: componentes e props, `useState`, `useEffect`, hook próprio (`useFetch`), formulários controlados,
renderização condicional, listas com `map` e `key`, `fetch` com `async/await` e componentes do React-Bootstrap
(`Navbar`, `Table`, `Card`, `Modal`, `Form`, `Badge`, `Alert`, `Spinner`).

## Ligando ao back-end Spring (Aula 15)

O back-end Java ainda não expõe API REST (os controladores entram na Aula 15). Por isso o front conversa com o
JSON Server. Quando os controladores existirem:

1. Troque `BASE_URL` em `src/services/api.js` pelo endereço do Spring (`http://localhost:8080`).
2. Ajuste os caminhos e os nomes dos campos em `api.js` e nos `*Service.js` ao formato que a API devolver.
3. As regras que hoje estão em `services/` (reservar estoque, impedir exclusão etc.) passam a ser responsabilidade do
   servidor, que as aplica dentro de uma transação. O front mantém só as validações de formulário.

> Observação: o JSON Server **não tem transação**. Por isso o front valida tudo antes de gravar. Com o Spring,
> essa garantia vem do `@Transactional`.
