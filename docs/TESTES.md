# Testes: estratégia, decisões e relatório de cobertura

Registro da **Aula 10** (suíte unitária) e da **Aula 11** (integração, dublês e cobertura).

## 1. Como rodar

```bash
mvn clean test              # unitários + integração (sufixos Test e IT) e gera o relatório do JaCoCo
mvn test -Prapido           # só os unitários (exclui os *IT)
mvn clean verify            # além de tudo isso, FALHA o build se a cobertura de linhas < 70%
# relatório navegável: target/site/jacoco/index.html
```

Os testes de persistência usam **H2 em memória em modo MySQL** (`src/test/resources/application.properties`):
não precisam do MySQL instalado. O `schema.sql` continua sendo a fonte da verdade e o Hibernate só valida.

## 2. Convenção de nomes

| Sufixo | Tipo | Exemplos |
|---|---|---|
| `Test` | Unitário: uma classe, rápido | `ProdutoTest`, `PedidoTest`, `ValidadorTest`, `ClienteServicoTest` (com mocks) |
| `IT` | Integração: várias peças juntas | `PedidoFluxoIT` (objetos reais), `PagamentoFluxoIT` (dublês), `ProdutoRepositoryIT`, `PersistenciaIT` (banco) |

O pipeline da Aula 15 poderá rodar os rápidos a cada push e os `IT` só no merge (perfil `rapido`).

## 3. Decisão: objeto real ou dublê?

Critério: use o real sempre que for rápido, determinístico e estiver sob controle da equipe. Substitua quando for
lento, instável, cobrar dinheiro ou ainda não existir. Cada dublê a mais reduz o que o teste de integração prova.

| Colaborador | Real ou dublê? | Argumento |
|---|---|---|
| Produto dentro do teste de pedido | **Real** | Em memória e determinístico; é justamente o encaixe `Pedido` + `Produto` + estoque que se quer provar. |
| Forma de pagamento (Pix, Boleto, Cartão) | **Real** | Já simulam a operadora de forma determinística (cartão `0000` recusa, `9999` fica fora do ar). |
| Emissor de comprovante (e-mail/PDF) | **Dublê** (`@Mock`) em `PagamentoFluxoIT`, **Fake** em outro teste do mesmo arquivo | Colaborador externo. O mock prova o que foi chamado (`verify`, `never`); o Fake (`EmissorDeComprovanteFake`) prova o resultado ("quais comprovantes saíram?") e não quebra quando a implementação muda. |
| Repositórios nos testes de **serviço** | **Dublê** (`@Mock`) | Testa-se a regra do serviço isolada do banco. |
| Repositórios nos testes de **persistência** | **Real** (H2) | Aí o que se prova é justamente o SQL, as chaves estrangeiras e a transação. |
| Relógio do sistema | **Real** | `LocalDate.now()` não é instável nos casos testados. Para o boleto vencido no meio do processamento, o teste "envelhece" o objeto por reflexão. |

## 4. Regra de negócio descoberta pelos testes de integração

Ao testar o fluxo inteiro (`PedidoFluxoIT`), apareceu uma regra que o código tinha mas ninguém tinha decidido
explicitamente: **o estoque é reservado quando o item entra no pedido, não quando ele é pago.**
Não é um bug de código, é uma lacuna de especificação. Consequências, agora cobertas por teste:

- pagamento recusado mantém a reserva e o pedido continua `ABERTO`, podendo ser pago de novo;
- pagar duas vezes não baixa o estoque duas vezes;
- só cancelar (ou excluir pedido aberto) devolve as unidades (`Pedido.cancelar()`, criado na Aula 13).

## 5. O que cada teste de integração prova

| Fluxo | O que o teste prova | Teste |
|---|---|---|
| Pedido completo | Total correto; PAGO; estoque baixa; item gravado; forma registrada | `PedidoFluxoIT.deveExecutarFluxoCompletoDePedido` |
| Vários itens | Total soma os produtos; estoque de cada um baixa | `PedidoFluxoIT.deveSomarPedidoComVariosProdutos` |
| Pagamento aprovado | PAGO; comprovante emitido com o pedido certo e o valor exato | `PagamentoFluxoIT` |
| Pagamento recusado | ABERTO; estoque e itens intactos; **nenhum** comprovante (`never()`); nada gravado | `PagamentoFluxoIT`, `PedidoFluxoIT`, `PersistenciaIT` |
| Pedido sem itens | Pagamento recusado com exceção; nada muda | `PedidoFluxoIT.deveRecusarPedidoSemItens` |
| Estoque insuficiente no meio | Item não entra; total não muda; pedido continua utilizável | `PedidoFluxoIT` |
| Rollback no banco | Falha no 2º item: nenhum pedido, nenhum item, estoque do 1º intacto | `PersistenciaIT.deveDesfazerTudoQuandoUmItemFalha` |
| Políticas de exclusão | RESTRICT, CASCADE, soft delete e a recusa do próprio banco | `PersistenciaIT` |
| Concorrência | Duas edições do mesmo produto: a segunda falha com mensagem de negócio | `PersistenciaIT`, `ProdutoRepositoryIT` |

## 6. O que fica FORA da medição de cobertura (e por quê)

Configurado em `pom.xml` (`<excludes>` do JaCoCo):

- `app/**` (classe `Aplicacao`): demonstração em console da Aula 09. Não tem regra de negócio, só imprime cenários.
- `EcommercePedidosBreakApplication`: apenas a linha `SpringApplication.run`.

Todo o resto entra na conta, inclusive configuração e DTOs. Nenhum teste foi escrito só para subir a porcentagem.

## 7. Relatório de cobertura (preencher depois de rodar `mvn clean test`)

> Os números abaixo **precisam ser preenchidos com o que o JaCoCo mostrar na sua máquina**. Eles não foram
> inventados aqui: o ambiente em que este código foi escrito não tinha Maven nem internet, então o relatório não
> pôde ser gerado. Guarde o número do **início** (antes de novos testes) e o do **final** e coloque os dois na
> descrição do Pull Request.

| Pacote | Linhas | Ramos | Meta (linhas) | Situação |
|---|---|---|---|---|
| `modelo` | _ % | _ % | 70% | |
| `modelo.pagamento` | _ % | _ % | 70% | |
| `servico` | _ % | _ % | 70% | |
| `excecao` | _ % | _ % | 70% | |
| `util` | _ % | _ % | 70% | |
| `repositorio` (interfaces) | n/a | n/a | n/a | interfaces sem linhas executáveis |
| **Total** | _ % | _ % | **70%** | |

Análise das lacunas (responder olhando as linhas vermelhas e os losangos amarelos do relatório):

1. Classe menos coberta: _______ . Contém regra de negócio? Se sim, falta teste; se não, registre o motivo.
2. `if` testados pela metade (losango amarelo): _______ .
3. Parte do sistema em que a equipe menos confia hoje, e por quê: _______ .

Pontos em que já se sabe que a cobertura de **ramos** tende a ficar mais baixa: `Pedido.cancelar` (combinações de
situação), `ProdutoServico`/`ClienteServico` (caminhos de tradução de exceção do banco) e `ImportadorDeProdutos`.
