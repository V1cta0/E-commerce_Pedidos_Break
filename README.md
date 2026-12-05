Projeto E-comerce Pedidos Break


# Sistema de Gestão de Pedidos — E-commerce

> Projeto integrador da Unidade Curricular **Desenvolvimento Back-end**
> Curso Superior de Tecnologia em Análise e Desenvolvimento de Sistemas — Turma CSTADS601

## Equipe / Squad

| Nome | Papel na Aula 01 |
|---|---|
| _(Victor Hugo Dos Santos)_ | Responsável do dia |
| _(Miguel Andrade Gallo)_ | |
| _(Luiz Gustavo Vieira)_ | |

## Descrição do desafio

_(Resuma aqui, com suas palavras, o desafio: uma equipe de desenvolvimento recebeu a demanda de
construir um sistema de gestão de pedidos para um e-commerce, contemplando cadastro de produtos,
clientes, pedidos e processamento de pagamentos.)_

## Funcionalidades previstas

- [x] Cadastro e gerenciamento de produtos (CRUD completo, soft delete, estoque, paginação)
- [x] Cadastro e gerenciamento de clientes (CRUD completo, CPF/CNPJ e e-mail únicos)
- [x] Criação e gerenciamento de pedidos (criar, pagar, enviar, cancelar, excluir)
- [x] Processamento de pagamentos (cartão, boleto, Pix)
- [x] Persistência em banco (MySQL) com transações "tudo ou nada" e políticas de exclusão
- [x] Testes automatizados (unitários e de integração) com relatório de cobertura (JaCoCo)
- [ ] Pipeline de CI/CD (Aula 15)
- [ ] API REST para consumo por um front-end (Aula 15)

## Tecnologias

- Java 17+ e Maven
- Spring Boot 3.5 (Web, Data JPA, Validation), Hibernate e MySQL
- JUnit 5, Mockito e H2 (testes), JaCoCo (cobertura)
- Git / GitHub (GitHub Actions entra na Aula 15)

## Estrutura de pastas

```
E-commerce_Pedidos_Break/
├── ecommerce-pedidos-break/            # back-end (Spring Boot)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/senai/ecommercepedidosbreak/
│   │   │   │   ├── modelo/             # domínio + mapeamento JPA (Produto, Cliente, Pedido, ItemPedido, pagamento/)
│   │   │   │   ├── repositorio/        # interfaces Spring Data (sem implementação escrita à mão)
│   │   │   │   ├── servico/            # regras de negócio e @Transactional
│   │   │   │   ├── excecao/            # exceções de negócio e mensagens
│   │   │   │   ├── util/               # Validador e PedidoUtils
│   │   │   │   └── app/                # demonstração em console (Aula 09)
│   │   │   └── resources/
│   │   │       ├── application.properties   # configuração (segredos vêm do ambiente)
│   │   │       └── schema.sql               # fonte da verdade do banco
│   │   └── test/
│   │       ├── java/...                # *Test = unitário, *IT = integração
│   │       └── resources/application.properties   # H2 em memória para os testes
│   └── pom.xml
├── frontend/                           # interface em React (Vite) + Bootstrap; veja frontend/README.md
├── docs/
│   ├── PERSISTENCIA.md                 # políticas de exclusão, transações, registro de migração
│   └── TESTES.md                       # estratégia de testes e relatório de cobertura
├── README.md
└── .gitignore
```

## Como rodar o projeto

**Pré-requisitos:** JDK 17 ou superior, Maven (ou o `mvnw` do projeto) e MySQL 8.

1. Crie o banco e as tabelas (o Spring **não** executa o `schema.sql` em MySQL):

   ```sql
   CREATE DATABASE IF NOT EXISTS ecommerce;
   USE ecommerce;
   SOURCE ecommerce-pedidos-break/src/main/resources/schema.sql;
   ```

2. Defina as variáveis de ambiente (a senha nunca vai para o Git):

   ```bash
   # Windows (PowerShell)          # Linux / macOS
   $env:DB_USER="root"             export DB_USER=root
   $env:DB_PASSWORD="sua_senha"    export DB_PASSWORD=sua_senha
   ```

   `DB_USER` é opcional (padrão `root`); `DB_PASSWORD` é obrigatória: sem ela a aplicação não sobe.

3. Suba a aplicação e rode os testes:

   ```bash
   cd ecommerce-pedidos-break
   mvn spring-boot:run          # sobe e valida o schema (ddl-auto=validate)
   mvn clean test               # unitários + integração, gera target/site/jacoco/index.html
   mvn test -Prapido            # só os unitários
   mvn clean verify             # falha se a cobertura de linhas ficar abaixo de 70%
   ```

   Os testes **não precisam do MySQL**: usam H2 em memória.

Mais detalhes em [`docs/PERSISTENCIA.md`](docs/PERSISTENCIA.md) e [`docs/TESTES.md`](docs/TESTES.md).

## Roadmap do projeto (por aula)

| Aula | Entrega |
|---|---|
| 01 | Repositório criado, estruturado, com README e commit inicial |
| 02 | Fluxo de branches e primeiro Pull Request revisado |
| 03 | Classe utilitária (Utils) do domínio |
| 04 | Classes de domínio inicial (Produto, Cliente, Pedido, ItemPedido) |
| 05 | Encapsulamento e abstração aplicados |
| 06 | Hierarquia de formas de pagamento (herança) |
| 07 | Relacionamentos entre classes do domínio |
| 08 | Módulo de pagamento polimórfico |
| 09 | Tratamento de exceções |
| 10 | Suíte de testes unitários |
| 11 | Suíte de testes de integração + relatório de cobertura |
| 12 | Persistência: conexão, Create e Read |
| 13 | Persistência: Update, Delete e padrão DAO/Repository |
| 14 | Migração para Spring Boot |
| 15 | API REST + pipeline CI/CD |
| 16 | Entrega final, documentação e apresentação |

## Combinado da equipe (ética e convivência)

1. _(regra 1 definida pela equipe)_
2. _(regra 2 definida pela equipe)_
3. _(regra 3 definida pela equipe)_

## Licença

Projeto acadêmico — Faculdade de Tecnologia SENAI "Antonio Adolpho Lobbe".
