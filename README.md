# 🚚 Logística API

API REST para gestão logística, desenvolvida em **Java com Spring Boot**. O sistema controla o cadastro de produtos, armazéns e clientes, o **estoque por armazém, com histórico de movimentações** e o **ciclo de vida dos pedidos** (criar, consultar, confirmar e cancelar, com baixa e devolução automática de estoque). Separação, despacho e entrega estão em desenvolvimento.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![Status](https://img.shields.io/badge/status-em_desenvolvimento-yellow)

## 💡 Sobre o projeto

Trabalho com rotinas de logística e vi de perto como planilhas e controles manuais geram retrabalho e erros. Este projeto nasceu para aplicar esse conhecimento em um sistema de verdade: uma API que centraliza os dados da operação e aplica as regras de negócio no código, em vez de depender de conferências manuais.

O projeto está sendo construído em fases, e cada fase fica registrada no histórico de commits do repositório.

## ✅ Funcionalidades (já implementadas)

- **CRUD de produtos**, com SKU único e preço com precisão monetária
- **CRUD de armazéns**, com nome único
- **CRUD de clientes**, com documento único
- **Busca de armazéns e clientes por nome**
- **Desativação em vez de exclusão:** produtos, armazéns e clientes são marcados como inativos, preservando o histórico
- **Reativação** de registros desativados
- **Listagem somente de ativos por padrão**, com opção de incluir os inativos
- **Verificação de duplicidade** (SKU, nome do armazém e documento), com resposta `409`
- **Validação de dados** de entrada, com respostas de erro claras
- **Tratamento global de erros**, com respostas padronizadas (400, 404 e 409)
- **Paginação** nas listagens
- **Controle de estoque por armazém:** saldo de cada produto em cada armazém
- **Movimentações de entrada, saída e ajuste**, com histórico imutável (saldo anterior e posterior em cada registro)
- **Bloqueio de saída acima do saldo:** a operação é recusada com `409` e o saldo não muda
- **Quantidade mínima** por item e consulta dos itens abaixo do mínimo
- **Transações:** o saldo e o histórico são gravados juntos, ou nenhum dos dois
- **Criação de pedidos** com vários itens, validando cliente, armazém e produtos ativos e **copiando o preço do produto** no momento da compra
- **Consulta de pedidos** por id ou em lista paginada, com filtros por status e por cliente
- **Confirmação de pedido:** dá baixa no estoque de cada item, **tudo ou nada** (se um item não tem saldo, nenhuma baixa é gravada)
- **Cancelamento de pedido** com motivo obrigatório, devolvendo o estoque apenas quando ele já tinha saído
- **Fluxo de status controlado:** transições inválidas são recusadas com `409`
- **Banco versionado** com migrations (Flyway)
- **Documentação interativa** da API com Swagger

## 🛠️ Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security) |
| Banco de dados | PostgreSQL 16 |
| Migrations | Flyway |
| Documentação | springdoc-openapi (Swagger UI) |
| Build | Maven |
| Infraestrutura | Docker e Docker Compose |
| Outros | Lombok |

## ▶️ Como rodar

### Pré-requisitos

- [Java 21](https://adoptium.net/) ou superior
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Git

### Passo a passo

```bash
# 1. Clonar o repositório
git clone https://github.com/araujosantos20/LogisticaAPI.git
cd LogisticaAPI

# 2. Subir o banco de dados PostgreSQL
docker compose up -d

# 3. Rodar a aplicação (Linux/macOS)
./mvnw spring-boot:run

#    No Windows
mvnw.cmd spring-boot:run
```

Ao iniciar, o Flyway cria as tabelas automaticamente. A API fica disponível em `http://localhost:8080`.

Para parar o banco de dados:

```bash
docker compose down
```

### Configuração

A conexão com o banco é lida de variáveis de ambiente, com valores padrão para o desenvolvimento local (definidos em `application.yaml` e `docker-compose.yaml`):

| Variável | Padrão |
|---|---|
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

> ⚠️ Os valores padrão servem apenas para desenvolvimento local. Em qualquer ambiente real, defina senhas próprias por variáveis de ambiente.

## 📖 Documentação da API

Com a aplicação rodando, acesse o Swagger UI para testar os endpoints:

👉 **http://localhost:8080/swagger-ui.html**

![Swagger UI - visão geral dos endpoints](docs/swagger.png)

### Endpoints

#### Produtos — `/produtos`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/produtos` | Cadastra um produto |
| `GET` | `/produtos` | Lista produtos (paginado) |
| `GET` | `/produtos/{id}` | Busca um produto pelo id |
| `PUT` | `/produtos/{id}` | Atualiza um produto |
| `DELETE` | `/produtos/{id}` | Desativa um produto |
| `PATCH` | `/produtos/{id}/reativar` | Reativa um produto |

#### Armazéns — `/armazens`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/armazens` | Cadastra um armazém |
| `GET` | `/armazens` | Lista armazéns (paginado) |
| `GET` | `/armazens/{id}` | Busca um armazém pelo id |
| `GET` | `/armazens/nome/{nome}` | Busca um armazém pelo nome |
| `PUT` | `/armazens/{id}` | Atualiza um armazém |
| `DELETE` | `/armazens/{id}` | Desativa um armazém |
| `PATCH` | `/armazens/{id}/reativar` | Reativa um armazém |

#### Clientes — `/clientes`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente |
| `GET` | `/clientes` | Lista clientes (paginado) |
| `GET` | `/clientes/{id}` | Busca um cliente pelo id |
| `GET` | `/clientes/nome/{nome}` | Busca um cliente pelo nome |
| `PUT` | `/clientes/{id}` | Atualiza um cliente |
| `DELETE` | `/clientes/{id}` | Desativa um cliente |
| `PATCH` | `/clientes/{id}/reativar` | Reativa um cliente |

#### Estoque e movimentações — `/estoques`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/estoques/movimentacoes` | Registra uma entrada, saída ou ajuste de estoque |
| `GET` | `/estoques/movimentacoes` | Lista o histórico de movimentações (paginado) |
| `GET` | `/estoques` | Lista os saldos por produto e armazém (paginado) |
| `GET` | `/estoques/abaixo-do-minimo` | Lista os itens com saldo abaixo do mínimo (paginado) |
| `PATCH` | `/estoques/{id}/minimo` | Define a quantidade mínima de um item |

#### Pedidos — `/pedidos`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/pedidos` | Cria um pedido com seus itens (status inicial `CRIADO`) |
| `GET` | `/pedidos` | Lista pedidos (paginado, do mais recente ao mais antigo), com filtros opcionais `status` e `clienteId` |
| `GET` | `/pedidos/{id}` | Busca um pedido pelo id, com os itens |
| `PATCH` | `/pedidos/{id}/confirmar` | Confirma o pedido e dá baixa no estoque |
| `PATCH` | `/pedidos/{id}/cancelar` | Cancela o pedido (exige motivo) e devolve o estoque, se for o caso |

### Exemplo: cadastrar um produto

**Requisição:** `POST /produtos`

```json
{
  "sku": "SKU-001",
  "nome": "Caixa de papelão",
  "categoria": "Embalagens",
  "preco": 10.50
}
```

**Resposta:** `201 Created`

```json
{
  "id": 1,
  "sku": "SKU-001",
  "nome": "Caixa de papelão",
  "categoria": "Embalagens",
  "preco": 10.50,
  "ativo": true,
  "criadoEm": "2026-12-14T02:14:29.887103"
}
```

![Swagger UI - requisição POST](docs/swagger-post.png)
![Swagger UI - resposta do POST](docs/swagger-post-response.png)

### Exemplo: registrar uma movimentação de estoque

**Requisição:** `POST /estoques/movimentacoes`

```json
{
  "produtoId": 1,
  "armazemId": 1,
  "tipo": "ENTRADA",
  "quantidade": 100,
  "motivo": "Compra do fornecedor"
}
```

**Resposta:** `201 Created`

```json
{
  "id": 1,
  "produtoId": 1,
  "armazemId": 1,
  "tipo": "ENTRADA",
  "quantidade": 100,
  "quantidadeAnterior": 0,
  "quantidadePosterior": 100,
  "motivo": "Compra do fornecedor",
  "criadoEm": "2026-12-21T10:15:30.123456"
}
```

![Swagger UI - saída recusada por saldo insuficiente (409)](docs/swagger-movimentacao-409.png)
![Swagger UI - entrada registrada com saldo anterior e posterior (201)](docs/swagger-movimentacao-201.png)

#### Regras de negócio do estoque

- Só produtos e armazéns **ativos** recebem movimentações.
- **`ENTRADA`:** soma a quantidade ao saldo. Se ainda não existe estoque para aquele produto neste armazém, ele é criado na primeira entrada.
- **`SAIDA`:** subtrai do saldo. Se a quantidade for maior que o saldo, a operação é recusada com `409` e **nada é gravado**.
- **`AJUSTE`:** define o saldo como a quantidade informada (contagem de inventário) e **exige um motivo**.
- Entradas e saídas exigem quantidade **maior que zero**.
- As movimentações são **imutáveis**: não podem ser alteradas nem apagadas. Para corrigir um erro, faz-se um novo lançamento (ajuste).
- O saldo só muda por movimentações. A única alteração direta em um item de estoque é a **quantidade mínima**.

### Exemplo: criar um pedido

**Requisição:** `POST /pedidos`

```json
{
  "clienteId": 1,
  "armazemId": 1,
  "itens": [
    { "produtoId": 1, "quantidade": 5 },
    { "produtoId": 2, "quantidade": 10 }
  ]
}
```

O preço de cada item **não vem na requisição**: a API copia o preço atual do produto, para que o pedido não mude se o preço for alterado depois.

**Resposta:** `201 Created`

```json
{
  "id": 1,
  "clienteId": 1,
  "clienteNome": "Empresa Exemplo Ltda",
  "armazemId": 1,
  "armazemNome": "Armazém Central",
  "status": "CRIADO",
  "total": 132.50,
  "itens": [
    {
      "produtoId": 1,
      "produtoNome": "Caixa de papelão",
      "produtoSku": "SKU-001",
      "quantidade": 5,
      "precoUnitario": 10.50,
      "subtotal": 52.50
    },
    {
      "produtoId": 2,
      "produtoNome": "Fita adesiva",
      "produtoSku": "SKU-002",
      "quantidade": 10,
      "precoUnitario": 8.00,
      "subtotal": 80.00
    }
  ],
  "criadoEm": "2026-12-28T14:02:11.482913"
}
```

> Os valores acima são ilustrativos.

### Exemplo: cancelar um pedido

**Requisição:** `PATCH /pedidos/1/cancelar`

```json
{
  "motivo": "Cliente desistiu da compra"
}
```

**Resposta:** `200 OK`, com o pedido em status `CANCELADO`. Se ele já estava confirmado, o estoque de cada item é devolvido por uma movimentação de `ENTRADA`.

![Swagger UI - confirmação recusada por estoque insuficiente (409)](docs/swagger-pedido-confirmar-409.png)
![Swagger UI - pedido cancelado com motivo (200)](docs/swagger-pedido-cancelado.png)

#### Fluxo de status do pedido

<p align="center">
  <img src="docs/fluxo-pedido.png" alt="Ciclo de vida do pedido e movimentação de estoque" width="420">
</p>

```mermaid
stateDiagram-v2
    [*] --> CRIADO
    CRIADO --> CONFIRMADO: confirmar (baixa no estoque)
    CONFIRMADO --> SEPARADO: separar (em breve)
    SEPARADO --> EM_TRANSITO: despachar (em breve)
    EM_TRANSITO --> ENTREGUE: entregar (em breve)
    CRIADO --> CANCELADO: cancelar
    CONFIRMADO --> CANCELADO: cancelar (devolve estoque)
    SEPARADO --> CANCELADO: cancelar (devolve estoque)
    ENTREGUE --> [*]
    CANCELADO --> [*]
```

#### Regras de negócio dos pedidos

- Um pedido precisa de **pelo menos um item**, e cada quantidade deve ser **maior que zero**.
- O **mesmo produto não pode aparecer duas vezes** no mesmo pedido (`400`).
- Cliente, armazém e produtos precisam estar **ativos** (`409`) e existir (`404`).
- O **preço é copiado do produto** na criação e o total é calculado pela API.
- **Criar** um pedido **não mexe no estoque**: a baixa só acontece na confirmação.
- **Confirmar** só é permitido em pedidos `CRIADO`. Cada item gera uma `SAIDA` com o motivo "Pedido: #id", **tudo ou nada**: se qualquer item não tiver saldo, a API responde `409` e nenhuma baixa é mantida.
- **Cancelar** é permitido em `CRIADO`, `CONFIRMADO` e `SEPARADO`, e exige um motivo. O estoque só é devolvido (uma `ENTRADA` por item) quando o pedido já tinha sido confirmado.
- Pedidos `EM_TRANSITO`, `ENTREGUE` ou `CANCELADO` não podem ser cancelados nem confirmados (`409`).

### Listagem e paginação

As listagens aceitam `page`, `size` e `sort`. Por padrão, retornam **apenas registros ativos**. Para incluir os desativados, use `incluirInativos=true`:

```
GET /produtos?page=0&size=10&sort=nome,asc
GET /produtos?incluirInativos=true
```

Os pedidos aceitam os filtros `status` e `clienteId`, e vêm do mais recente ao mais antigo por padrão:

```
GET /pedidos?status=CONFIRMADO
GET /pedidos?clienteId=1&status=CRIADO
```

Um filtro sem resultados devolve `200` com a lista vazia; já buscar um pedido por um id que não existe devolve `404`.

![Swagger UI - requisição GET](docs/swagger-get.png)
![Swagger UI - resposta do GET](docs/swagger-get-response.png)

### Respostas de erro

Os erros seguem o formato `ProblemDetail` do Spring:

| Status | Quando acontece |
|---|---|
| `400 Bad Request` | Dados inválidos (campo vazio, valor fora do permitido), corpo da requisição malformado ou regra de negócio violada (ex.: quantidade zero, ajuste sem motivo, produto repetido no pedido) |
| `404 Not Found` | Recurso não encontrado (cliente, armazém, produto ou pedido) |
| `409 Conflict` | Dado único repetido (ex.: SKU, nome do armazém ou documento já cadastrado), produto, armazém ou cliente inativo, saldo de estoque insuficiente ou transição de status inválida (ex.: confirmar um pedido já cancelado) |

Exemplo (`409`):

```json
{
  "title": "Conflito de dados",
  "status": 409,
  "detail": "Já existe um produto com este SKU!"
}
```

Exemplo (`400`, JSON malformado):

```json
{
  "title": "JSON inválido",
  "status": 400,
  "detail": "O corpo da requisição é inválido. Verifique as aspas, as vírgulas e se os números decimais usam ponto (ex.: 10.50)."
}
```

Exemplo (`409`, saída acima do saldo):

```json
{
  "title": "Estoque insuficiente",
  "status": 409,
  "detail": "Saldo insuficiente, verificar estoque!"
}
```

## 🗄️ Modelo de dados

```mermaid
erDiagram
    PRODUTO {
        bigint id PK
        varchar sku UK
        varchar nome
        varchar categoria
        numeric preco
        boolean ativo
        timestamp criado_em
    }
    ARMAZEM {
        bigint id PK
        varchar nome UK
        varchar localizacao
        boolean ativo
    }
    CLIENTE {
        bigint id PK
        varchar nome
        varchar documento UK
        varchar email
        varchar endereco
        boolean ativo
    }
    ESTOQUE {
        bigint id PK
        bigint produto_id FK
        bigint armazem_id FK
        int quantidade
        int quantidade_minima
    }
    MOVIMENTACAO_ESTOQUE {
        bigint id PK
        bigint estoque_id FK
        varchar tipo
        int quantidade
        int quantidade_anterior
        int quantidade_posterior
        varchar motivo
        timestamp criado_em
    }
    PEDIDO {
        bigint id PK
        bigint cliente_id FK
        bigint armazem_id FK
        varchar status
        numeric total
        varchar motivo_cancelamento
        timestamp criado_em
        timestamp atualizado_em
    }
    ITEM_PEDIDO {
        bigint id PK
        bigint pedido_id FK
        bigint produto_id FK
        int quantidade
        numeric preco_unitario
    }
    ENTREGA {
        bigint id PK
        bigint pedido_id FK
        varchar transportadora
        varchar codigo_rastreio
        date previsao_entrega
        timestamp data_entrega
        timestamp criado_em
    }
    PRODUTO ||--o{ ESTOQUE : possui
    ARMAZEM ||--o{ ESTOQUE : armazena
    ESTOQUE ||--o{ MOVIMENTACAO_ESTOQUE : registra
    CLIENTE ||--o{ PEDIDO : faz
    ARMAZEM ||--o{ PEDIDO : atende
    PEDIDO ||--|{ ITEM_PEDIDO : contem
    PRODUTO ||--o{ ITEM_PEDIDO : "e vendido em"
    PEDIDO ||--o| ENTREGA : gera
```

Cada produto tem no máximo um registro de estoque por armazém (`UNIQUE` em `produto_id` + `armazem_id`). Um produto aparece no máximo uma vez em cada pedido (`UNIQUE` em `pedido_id` + `produto_id`), e cada pedido tem no máximo uma entrega. A tabela `entrega` já existe no banco e será usada nas próximas etapas da Fase 3.

## 🧠 Decisões técnicas

- **Flyway para versionar o banco:** o esquema do banco evolui por scripts SQL (`V1`, `V2`, `V3`...), e o Hibernate só valida (`ddl-auto: validate`). Assim, o banco é reproduzível em qualquer máquina e as mudanças ficam no histórico.
- **DTOs com `record`:** a API recebe e devolve objetos próprios, sem expor as entidades do banco diretamente. Isso protege o modelo interno e permite validar a entrada.
- **`BigDecimal` para valores monetários:** evita erros de arredondamento que acontecem com `double`.
- **Desativação em vez de exclusão:** em logística, o histórico importa. Apagar um armazém, produto ou cliente com movimentações quebraria o rastreio, então o registro é apenas marcado como inativo.
- **Tratamento global de erros:** um único `@RestControllerAdvice` converte as exceções do sistema em respostas HTTP padronizadas, mantendo os controllers simples.
- **Camadas separadas:** `controller` (HTTP), `service` (regras de negócio) e `repository` (banco), para facilitar manutenção e testes.
- **Histórico imutável de movimentações:** cada alteração de saldo gera um registro com a quantidade anterior e a posterior, o que torna o estoque auditável.
- **`@Transactional` na movimentação:** atualizar o saldo e gravar o histórico acontecem na mesma transação. Se algo falhar no meio, nada é gravado.
- **Regras no código e rede de segurança no banco:** o service valida as regras e devolve mensagens claras, e os `CHECK` e `UNIQUE` do banco impedem dados inválidos (como saldo negativo) mesmo se algo escapar.
- **Estoque criado sob demanda:** o registro de estoque nasce na primeira entrada ou ajuste, e uma saída em um item sem estoque é tratada como saldo insuficiente.
- **Configuração por variáveis de ambiente:** credenciais não ficam fixas no código.
- **Preço copiado para o item do pedido:** o `precoUnitario` é gravado no `ItemPedido` na criação e nunca lido do cliente. Assim o pedido continua com o valor da época, mesmo que o produto mude de preço.
- **Baixa de estoque só na confirmação:** criar um pedido não reserva estoque. Um pedido abandonado não trava saldo, e a verificação de disponibilidade acontece no momento que importa.
- **Confirmação "tudo ou nada":** o `confirmar` chama o `EstoqueService` para cada item dentro de uma única transação. Se um item falhar, o Spring desfaz as saídas anteriores e o pedido continua `CRIADO`.
- **Devolução condicional no cancelamento:** o estoque só volta se o pedido já tinha saído dele (`CONFIRMADO` ou `SEPARADO`). Devolver um pedido `CRIADO` criaria estoque do nada.
- **Status como `enum` gravado como texto:** `@Enumerated(EnumType.STRING)` com `CHECK` no banco, para que a ordem dos valores no código nunca corrompa os dados.
- **Consultas com filtros opcionais por derived queries:** o service escolhe o método do repository conforme os filtros recebidos, sem JPQL complexo.

## 🎓 Aprendizados

- **Flyway:** automação e versionamento do banco de dados por meio de scripts de migração.
- **Spring Data JPA:** acesso simplificado ao banco, com consultas criadas a partir do nome dos métodos (como `findByAtivoTrue` e `existsBySkuAndIdNot`).
- **Validação de duplicidade:** tratamento do erro `409 Conflict` para dados repetidos, inclusive na atualização de um registro (ignorando o próprio registro).
- **Desativação lógica:** como desativar e reativar um registro usando os métodos HTTP corretos (`DELETE` e `PATCH`).
- **Tratamento de erros:** padronização das respostas de erro (400, 404 e 409) em um único ponto da aplicação.
- **Transações (`@Transactional`):** como garantir que o saldo e o histórico sejam gravados juntos.
- **Relacionamentos JPA:** `@ManyToOne` com carregamento `LAZY`, e consultas com `@Query` (JPQL), como a dos itens abaixo do mínimo.
- **Enums no banco:** gravar o tipo da movimentação como texto (`EnumType.STRING`) e validar com `CHECK`.
- **Relacionamentos 1:N com cascata:** `@OneToMany(mappedBy, cascade = ALL)` e um método auxiliar (`adicionarItem`) que mantém os dois lados da relação sincronizados.
- **Transações entre serviços:** como um `@Transactional` que chama outro reaproveita a mesma transação, e como uma exceção não tratada gera *rollback* de tudo.
- **Máquina de estados:** controlar quais transições de status são permitidas e recusar as inválidas com `409`.
- **Validação de entrada:** escolher as anotações certas para cada tipo (`@NotNull @Positive` em números, `@NotBlank` em textos) e `@Valid` em listas aninhadas.
- **Consultas paginadas com filtros opcionais** e ordenação padrão com `@PageableDefault`.

## 🧰 Problemas comuns

- **`failed to connect to the docker API`:** o Docker Desktop não está aberto. Inicie-o e aguarde a mensagem "Engine running".
- **Porta 5432 em uso:** já existe um PostgreSQL rodando na máquina. Pare-o ou mude a porta no `docker-compose.yaml`.
- **Erro 500 no Swagger ao listar:** o Swagger envia `sort=string` por padrão. Apague o valor do campo `sort` ou use `nome,asc`.

## 📁 Estrutura do projeto

```
src/main/java/br/com/logistica/logisticaapi
 ├─ config        configurações (segurança)
 ├─ controller    endpoints REST
 ├─ domain        entidades JPA
 ├─ dto           objetos de entrada e saída (records)
 ├─ exception     exceções próprias e tratamento global
 ├─ repository    acesso ao banco (Spring Data JPA)
 └─ service       regras de negócio

src/main/resources
 ├─ application.yaml
 └─ db/migration   scripts do Flyway
```

## 🗺️ Roadmap

- [x] **Fase 0:** estrutura do projeto, Docker Compose e conexão com o banco
- [x] **Fase 1:** CRUD de produtos, armazéns e clientes, validação, erros e Swagger
- [x] **Fase 2:** controle de estoque por armazém e movimentações (entrada, saída, ajuste)
- [ ] **Fase 3 (em andamento):** pedidos, fluxo de status e entregas
  - [x] Criar e consultar pedidos
  - [x] Confirmar pedido (baixa de estoque) e cancelar pedido (devolução de estoque)
  - [ ] Separar, despachar (criar entrega) e entregar
  - [ ] Controle de concorrência no estoque (lock)
- [ ] **Fase 4:** autenticação com JWT e perfis de acesso (ADMIN e OPERADOR)
- [ ] **Fase 5:** relatórios e consultas (entregas atrasadas, giro de estoque, filtros avançados)
- [ ] **Fase 6:** testes automatizados (JUnit e Mockito)
- [ ] **Fase 7:** Dockerfile e CI com GitHub Actions
- [ ] **Fase 8:** deploy e documentação final

> 🔒 **Segurança:** por enquanto a API está sem autenticação (todas as rotas liberadas), apenas para facilitar o desenvolvimento. A autenticação com JWT entra na Fase 4, antes de qualquer deploy.

## 👤 Autor

**Mateus dos Santos Araujo**
Tecnólogo em Análise e Desenvolvimento de Sistemas · Desenvolvedor Java

- LinkedIn: [linkedin.com/in/mateus-sanjo](https://www.linkedin.com/in/mateus-sanjo)
- GitHub: [github.com/araujosantos20](https://github.com/araujosantos20)