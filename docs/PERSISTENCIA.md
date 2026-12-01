# Persistência: políticas de exclusão, transações e migração para o Spring

Registro das decisões das **Aulas 12, 13 e 14**. Fonte da verdade do banco: `src/main/resources/schema.sql`.

## 1. Políticas de exclusão (Aula 13)

Pergunta que decidiu cada caso: *se o registro-pai desaparecer, o dependente ainda faz sentido sozinho?*
Se não faz, é composição (CASCADE). Se faz, é associação (RESTRICT).

| Situação | Política | Argumento de negócio | Onde está implementado |
|---|---|---|---|
| Excluir pedido que tem itens | **CASCADE** | Composição: o item não existe fora do pedido. | `fk_item_pedido ... ON DELETE CASCADE` e `@OneToMany(cascade = ALL, orphanRemoval = true)` |
| Excluir cliente que tem pedidos | **RESTRICT** | O pedido é registro fiscal e histórico de vendas; não pode sumir com o cadastro. | `fk_pedido_cliente ... ON DELETE RESTRICT`; `ClienteServico.remover` confere antes e traduz a recusa do banco |
| Excluir produto que está em pedidos | **RESTRICT + soft delete** | O pedido antigo precisa do produto que foi vendido. O produto sai de linha, não do banco. | `fk_item_produto ... ON DELETE RESTRICT`; coluna `ativo`; `ProdutoServico.inativar` / `reativar` |
| Excluir produto que nunca foi vendido | **Exclusão física permitida** | Nada depende dele; não há histórico a proteger. | `ProdutoServico.excluir` |
| Excluir pedido já pago | **Não se exclui: cancela-se** | Pedido pago é registro fiscal. Muda a situação para `CANCELADO` e o estoque volta. | `Pedido.cancelar()`, `PedidoServico.cancelar`; `PedidoServico.excluir` recusa pedido PAGO/ENVIADO/ENTREGUE |

Detalhes que valem registro:

- Pedido **ABERTO** pode ser excluído: o estoque que ele reservou é devolvido antes de apagar.
- O CASCADE é conveniente e silencioso. Por isso só existe onde o dependente não tem existência própria
  (pedido -> itens). **Nunca** foi usado em cliente -> pedido.
- A regra vale em **duas camadas**: o serviço confere antes e responde em linguagem de negócio; o banco
  recusa de qualquer jeito se alguém tentar por fora (testado em `PersistenciaIT`).
- **Custo do soft delete:** toda consulta da vitrine precisa filtrar `ativo`. O filtro mora em um lugar só
  (`ProdutoRepository.findByAtivoTrue` e as versões paginada e de serviço). Se criarem uma consulta nova de
  vitrine, ela precisa passar por ali.

## 2. Transação (Aula 13)

Criar um pedido são três gravações: o pedido, os itens e a baixa de estoque. `PedidoServico.criar` é uma
única transação (`@Transactional`): ou acontece por inteiro, ou nada é gravado.

- **Regra de negócio descoberta ao testar (Aula 11):** o estoque é **reservado quando o item entra no pedido**,
  não quando ele é pago. Consequências: pagamento recusado mantém a reserva (o cliente pode tentar de novo);
  só o cancelamento (ou a exclusão do pedido aberto) devolve as unidades.
- **`rollbackFor = ECommerceException.class`**: nossas exceções de negócio são *checked* (Aula 09) e o Spring,
  por padrão, só desfaz em *unchecked*. Sem isso, uma `EstoqueInsuficienteException` no meio do laço faria
  COMMIT do que já foi feito. O teste `PersistenciaIT.deveDesfazerTudoQuandoUmItemFalha` prova o rollback.
- No JDBC puro (Aula 13) a conexão era passada como parâmetro a todos os DAOs. No Spring isso é automático:
  todos os repositórios chamados dentro do mesmo método `@Transactional` compartilham a mesma transação.
- A transação fica no **serviço**, não no repositório: é o serviço que sabe quais gravações formam uma
  operação de negócio.

## 3. Cuidados de UPDATE e DELETE (Aula 13) no mundo Spring

| Cuidado no JDBC | Equivalente aqui |
|---|---|
| `WHERE` em todo UPDATE/DELETE | O JPA gera o `WHERE id = ?`; nenhum SQL de alteração é escrito à mão. |
| Id validado antes de alterar | `atualizar` lança `IllegalArgumentException` para objeto sem id. |
| `executeUpdate() == 0` tratado | `existsById` / `findById` + `ProdutoNaoEncontradoException`: nunca finge que gravou. |
| `SQLIntegrityConstraintViolationException` traduzida | `DataIntegrityViolationException` -> `RepositorioException` com mensagem de negócio e causa preservada. |
| Atualização parcial (só o estoque) | `ProdutoServico.ajustarEstoque` + `@DynamicUpdate`: o UPDATE leva só as colunas alteradas. |
| Concorrência otimista (coluna de versão) | `@Version` nas quatro tabelas; conflito vira `RepositorioException` ("alterado por outra pessoa"). |
| Paginação (`LIMIT`/`OFFSET`) | `ProdutoServico.listarAtivos(pagina, tamanho)` com `Pageable`. |
| Auditoria (data da última alteração) | `atualizado_em`, preenchida por `@PrePersist`/`@PreUpdate`. |

## 4. Registro de migração (Aula 14)

| Antes (Aulas 12-13, JDBC) | Depois (Aula 14, Spring) | Situação |
|---|---|---|
| `ConexaoFactory` + `database.properties` | `application.properties` com `${DB_USER:root}` e `${DB_PASSWORD}` | Substituído |
| `ProdutoDAO` / `ClienteDAO` / `PedidoDAO` (SQL à mão, `ResultSet`) | `ProdutoRepository` / `ClienteRepository` / `PedidoRepository` / `ItemPedidoRepository` (interfaces) | Substituído |
| `RepositorioException` (traduz `SQLException`) | Mantida; agora traduz `DataIntegrityViolationException` etc. | **Preservado** |
| Ficha de mapeamento classe -> tabela | Anotações JPA nas entidades (`@Entity`, `@Column`, `@Enumerated(STRING)`...) | Substituído (mesma informação, outro lugar) |
| `schema.sql` | Igual; o Hibernate só valida (`ddl-auto=validate`) | **Preservado** |
| `setAutoCommit(false)` / commit / rollback | `@Transactional` no serviço | Substituído |
| `new` + montagem manual dos objetos | Injeção por construtor, `@Service`, `@Component` | Substituído |
| Validações da Aula 09 nos construtores | Idênticas; o JPA preenche por reflexão, então o domínio mantém as duas defesas | **Preservado** |
| Suíte de testes das Aulas 10 e 11 | Intacta; o domínio continua testável sem Spring | **Preservado** |

Contagem de linhas (Aula 14, "o que se ganhou"): como o projeto da equipe não chegou a ter DAOs em JDBC, a
comparação é feita contra o que o JDBC exigiria. Os quatro repositórios deste projeto somam cerca de 100 linhas
(com comentários); um DAO em JDBC puro para uma só entidade, como o `ProdutoDAO` da Aula 12, tinha ~150.
O que se perdeu é o controle explícito do SQL; saber quando ele faz falta é o motivo de as Aulas 12 e 13 existirem.

Decisões de mapeamento a conhecer:

- `@ManyToOne` está `LAZY` (o padrão do JPA é `EAGER`). Para ler um pedido **com** os itens usa-se a consulta
  `@Query ... JOIN FETCH` (`buscarComItensPorNumero`), evitando `LazyInitializationException` e o problema N+1.
- A forma de pagamento (`Pix`, `Boleto`, `CartaoCredito`) **não é uma entidade**: o pedido guarda só o nome da
  forma e a data do pagamento (`forma_pagamento`, `data_pagamento`). O objeto `FormaPagamento` existe durante o
  pagamento e não é recarregado do banco.
- `Endereco` é `@Embeddable`: as colunas ficam dentro da tabela `cliente`, todas opcionais.
- `Funcionario` continua apenas no domínio (não faz parte do CRUD pedido pela Aula 13).

## 5. Pendências conscientes

- API REST e pipeline de CI/CD são a **Aula 15** (ainda não entregue; o `spring-boot-starter-web` já está no `pom.xml`).
- O `Aplicacao` (demonstração em console da Aula 09) continua existindo e usa um cadastro em memória próprio,
  para seguir rodando sem banco.
