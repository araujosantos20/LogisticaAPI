# Logística API

API REST para gerenciamento de operações logísticas, desenvolvida com **Java 21 e Spring Boot**. O projeto reúne o cadastro de produtos, armazéns e clientes com funcionalidades de controle de estoque por armazém e registro do histórico de movimentações.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![Status](https://img.shields.io/badge/status-em_desenvolvimento-yellow)

## Sobre o projeto

Trabalho com rotinas de logística e pude observar como controles manuais e planilhas podem gerar retrabalho, inconsistências e dificuldade de acompanhar as operações. A partir dessa experiência, comecei a desenvolver esta API para aplicar conceitos de desenvolvimento backend em um cenário próximo de um sistema real.

A aplicação está sendo construída em etapas, com foco na organização das responsabilidades, persistência de dados, regras de negócio e evolução gradual das funcionalidades.

Atualmente, além dos cadastros básicos, o sistema permite controlar o saldo de produtos em diferentes armazéns e registrar operações de entrada, saída e ajuste, mantendo o histórico das alterações.

## Funcionalidades implementadas

### Cadastros e gerenciamento

- Cadastro, consulta, atualização e desativação de produtos.
- Cadastro, consulta, atualização e desativação de armazéns.
- Cadastro, consulta, atualização e desativação de clientes.
- Busca de armazéns e clientes por nome.
- Validação de unicidade de SKU, nome do armazém e documento do cliente.
- Reativação de produtos, armazéns e clientes desativados.
- Desativação lógica: os registros são marcados como inativos, em vez de removidos fisicamente.
- Listagens paginadas, com opção de incluir registros inativos.

### Controle de estoque

- Controle de saldo por combinação de produto e armazém.
- Criação do registro de estoque na primeira movimentação, quando ainda não existe saldo cadastrado para aquela combinação.
- Registro de movimentações dos tipos `ENTRADA`, `SAIDA` e `AJUSTE`.
- Atualização automática do saldo após cada movimentação.
- Armazenamento da quantidade anterior e posterior à operação.
- Registro de motivo para movimentações do tipo `AJUSTE`.
- Bloqueio de saída quando a quantidade solicitada supera o saldo disponível.
- Bloqueio de movimentações para produtos ou armazéns inativos.
- Consulta do histórico de movimentações.
- Consulta dos saldos de estoque.
- Consulta de estoques abaixo ou no limite da quantidade mínima.
- Definição da quantidade mínima de cada registro de estoque.

### Validação e tratamento de erros

- Validação dos dados recebidos com Jakarta Validation.
- Verificação de conflitos de dados únicos.
- Tratamento global de exceções com `@RestControllerAdvice`.
- Respostas padronizadas utilizando `ProblemDetail`.
- Tratamento de recursos não encontrados, dados inválidos, JSON malformado, conflitos e regras de negócio.

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2.0 |
| API REST | Spring Web MVC |
| Persistência | Spring Data JPA / Hibernate |
| Validação | Jakarta Validation |
| Segurança | Spring Security (rotas liberadas durante o desenvolvimento) |
| Banco de dados | PostgreSQL 16 |
| Versionamento do banco | Flyway |
| Documentação da API | Springdoc OpenAPI / Swagger UI |
| Build e dependências | Maven |
| Ambiente do banco | Docker e Docker Compose |
| Outros | Lombok |

## Arquitetura

O projeto utiliza uma organização em camadas para separar as responsabilidades da aplicação:

```text
br.com.logistica.logisticaapi
├── config
│   └── SecurityConfig
├── controller
│   ├── ArmazemController
│   ├── ClienteController
│   ├── EstoqueController
│   └── ProdutoController
├── domain
│   ├── Armazem
│   ├── Cliente
│   ├── Estoque
│   ├── MovimentacaoEstoque
│   ├── Produto
│   └── TipoMovimentacao
├── dto
│   ├── ArmazemRequest / ArmazemResponse
│   ├── ClienteRequest / ClienteResponse
│   ├── EstoqueMinimoRequest / EstoqueResponse
│   ├── MovimentacaoRequest / MovimentacaoResponse
│   └── ProdutoRequest / ProdutoResponse
├── exception
│   ├── ConflitoException
│   ├── EstoqueInsuficienteException
│   ├── GlobalExceptionHandler
│   ├── RecursoNaoEncontradoException
│   └── RegraDeNegocioException
├── repository
│   ├── ArmazemRepository
│   ├── ClienteRepository
│   ├── EstoqueRepository
│   ├── MovimentacaoEstoqueRepository
│   └── ProdutoRepository
└── service
    ├── ArmazemService
    ├── ClienteService
    ├── EstoqueService
    └── ProdutoService
```

**Responsabilidades das camadas:**

- `controller`: recebe as requisições HTTP, valida os dados de entrada e define as respostas.
- `service`: concentra as regras de negócio e coordena as operações.
- `repository`: realiza o acesso e as consultas ao banco por meio do Spring Data JPA.
- `domain`: representa as entidades persistidas e os tipos de domínio.
- `dto`: define os objetos de entrada e saída da API.
- `exception`: reúne exceções específicas e o tratamento global de erros.
- `config`: concentra configurações da aplicação.

## Como executar

### Pré-requisitos

- Java 21.
- Docker Desktop.
- Git.

Não é necessário instalar o PostgreSQL diretamente na máquina: o banco é executado em um container Docker.

### 1. Clone o repositório

```bash
git clone https://github.com/araujosantos20/logisticaAPI.git
cd logisticaAPI
```

### 2. Inicie o banco de dados

```bash
docker compose up -d
```

O Docker Compose cria o container `logistica-db`, utilizando a imagem PostgreSQL 16 e um volume persistente chamado `pgdata`.

### 3. Execute a aplicação

No Windows:

```bash
mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

Na inicialização, o Flyway executa as migrations pendentes e o Hibernate valida o mapeamento das entidades em relação ao esquema do banco (`ddl-auto: validate`).

### Configuração do banco

A aplicação utiliza as seguintes variáveis de ambiente:

| Variável | Valor padrão |
|---|---|
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

A URL de conexão configurada no projeto é `jdbc:postgresql://localhost:5432/logistica`.

Os valores padrão são destinados ao ambiente local de desenvolvimento. Não utilize essas credenciais em ambientes de produção.

### Encerrar o ambiente

Para parar os containers:

```bash
docker compose down
```

O volume `pgdata` é mantido. Para remover também os dados persistidos do banco, seria necessário utilizar `docker compose down -v`. Essa operação apaga os dados armazenados no volume.

## Documentação interativa

Com a aplicação em execução, a documentação Swagger UI pode ser acessada em:

**http://localhost:8080/swagger-ui.html**

A interface permite visualizar os endpoints, consultar os parâmetros e testar as requisições.

![Swagger UI - visão geral dos endpoints](docs/swagger.png)

## Endpoints

Todas as rotas abaixo utilizam o prefixo `http://localhost:8080`.

### Produtos — `/produtos`

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `POST` | `/produtos` | Cadastra um produto | `201 Created` |
| `GET` | `/produtos` | Lista produtos com paginação | `200 OK` |
| `GET` | `/produtos/{id}` | Busca um produto pelo ID | `200 OK` |
| `PUT` | `/produtos/{id}` | Atualiza os dados de um produto | `200 OK` |
| `DELETE` | `/produtos/{id}` | Desativa um produto | `204 No Content` |
| `PATCH` | `/produtos/{id}/reativar` | Reativa um produto | `200 OK` |

O endpoint de listagem aceita o parâmetro `incluirInativos`, que por padrão é `false`.

### Armazéns — `/armazens`

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `POST` | `/armazens` | Cadastra um armazém | `201 Created` |
| `GET` | `/armazens` | Lista armazéns com paginação | `200 OK` |
| `GET` | `/armazens/{id}` | Busca um armazém pelo ID | `200 OK` |
| `GET` | `/armazens/nome/{nome}` | Busca um armazém pelo nome | `200 OK` |
| `PUT` | `/armazens/{id}` | Atualiza os dados de um armazém | `200 OK` |
| `DELETE` | `/armazens/{id}` | Desativa um armazém | `204 No Content` |
| `PATCH` | `/armazens/{id}/reativar` | Reativa um armazém | `200 OK` |

O endpoint de listagem aceita o parâmetro `incluirInativos`, que por padrão é `false`.

### Clientes — `/clientes`

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente | `201 Created` |
| `GET` | `/clientes` | Lista clientes com paginação | `200 OK` |
| `GET` | `/clientes/{id}` | Busca um cliente pelo ID | `200 OK` |
| `GET` | `/clientes/nome/{nome}` | Busca um cliente pelo nome | `200 OK` |
| `PUT` | `/clientes/{id}` | Atualiza os dados de um cliente | `200 OK` |
| `DELETE` | `/clientes/{id}` | Desativa um cliente | `204 No Content` |
| `PATCH` | `/clientes/{id}/reativar` | Reativa um cliente | `200 OK` |

O endpoint de listagem aceita o parâmetro `incluirInativos`, que por padrão é `false`.

### Estoque e movimentações — `/estoques`

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `GET` | `/estoques` | Lista os saldos de estoque com paginação | `200 OK` |
| `GET` | `/estoques/abaixo-do-minimo` | Lista estoques cuja quantidade está abaixo ou igual ao mínimo configurado | `200 OK` |
| `PATCH` | `/estoques/{id}/minimo` | Define a quantidade mínima de um registro de estoque | `200 OK` |
| `POST` | `/estoques/movimentacoes` | Registra uma entrada, saída ou ajuste | `201 Created` |
| `GET` | `/estoques/movimentacoes` | Lista o histórico de movimentações com paginação | `200 OK` |

**Observação:** o `{id}` de `/estoques/{id}/minimo` corresponde ao ID do registro de estoque, e não ao ID do produto.

### Parâmetros de paginação

As listagens que retornam `Page` aceitam os parâmetros padrão do Spring Data:

| Parâmetro | Descrição | Exemplo |
|---|---|---|
| `page` | Número da página, começando em zero | `page=0` |
| `size` | Quantidade de registros por página | `size=10` |
| `sort` | Campo e direção da ordenação | `sort=nome,asc` |

Exemplos:

```http
GET /produtos?page=0&size=10&sort=nome,asc
GET /armazens?page=0&size=5
GET /estoques/movimentacoes?page=0&size=20&sort=criadoEm,desc
```

Para produtos, armazéns e clientes, é possível incluir registros inativos:

```http
GET /produtos?incluirInativos=true
GET /armazens?incluirInativos=true
GET /clientes?incluirInativos=true
```

As listagens de estoque e movimentações não possuem esse filtro.

## Exemplos de requisições

### Cadastrar um produto

`POST /produtos`

```json
{
  "sku": "SKU-001",
  "nome": "Caixa de papelão",
  "categoria": "Embalagens",
  "preco": 10.50
}
```

### Cadastrar um armazém

`POST /armazens`

```json
{
  "nome": "Armazém Central",
  "localizacao": "São Paulo - SP"
}
```

### Cadastrar um cliente

`POST /clientes`

```json
{
  "nome": "Cliente Exemplo",
  "documento": "12345678900",
  "email": "cliente@exemplo.com",
  "endereco": "São Paulo - SP"
}
```

### Registrar uma entrada de estoque

`POST /estoques/movimentacoes`

```json
{
  "produtoId": 1,
  "armazemId": 1,
  "tipo": "ENTRADA",
  "quantidade": 100,
  "motivo": "Recebimento de mercadoria"
}
```

### Registrar uma saída de estoque

`POST /estoques/movimentacoes`

```json
{
  "produtoId": 1,
  "armazemId": 1,
  "tipo": "SAIDA",
  "quantidade": 15,
  "motivo": "Separação de pedido"
}
```

A saída é recusada quando a quantidade solicitada é maior que o saldo disponível.

### Registrar um ajuste de estoque

`POST /estoques/movimentacoes`

```json
{
  "produtoId": 1,
  "armazemId": 1,
  "tipo": "AJUSTE",
  "quantidade": 80,
  "motivo": "Correção após inventário"
}
```

No ajuste, a quantidade informada passa a ser o novo saldo. O motivo é obrigatório.

### Definir quantidade mínima

`PATCH /estoques/1/minimo`

```json
{
  "quantidadeMinima": 20
}
```

O ID utilizado na rota identifica o registro de estoque que terá seu limite mínimo atualizado.

## Regras de negócio do estoque

O controle de estoque considera a combinação entre produto e armazém. Assim, o mesmo produto pode possuir saldos independentes em diferentes locais.

| Tipo | Comportamento |
|---|---|
| `ENTRADA` | Soma a quantidade informada ao saldo atual. |
| `SAIDA` | Subtrai a quantidade informada, desde que exista saldo suficiente. |
| `AJUSTE` | Define a quantidade informada como o novo saldo e exige um motivo. |

Cada movimentação registra:

- Tipo da operação.
- Quantidade movimentada.
- Saldo anterior.
- Saldo posterior.
- Motivo informado, quando aplicável.
- Data e hora do registro.

O método responsável pelo registro utiliza `@Transactional`, para manter a atualização do saldo e a gravação do histórico dentro da mesma transação.

## Respostas de erro

As exceções são centralizadas no `GlobalExceptionHandler`, que utiliza `ProblemDetail` para estruturar as respostas.

| Status | Situação |
|---|---|
| `400 Bad Request` | Dados inválidos, JSON malformado, tipo de parâmetro incorreto ou regra de negócio violada. |
| `404 Not Found` | Produto, armazém, cliente ou registro de estoque não encontrado. |
| `409 Conflict` | Dados duplicados, tentativa de movimentar produto/armazém inativo ou estoque insuficiente. |

Exemplo de conflito:

```json
{
  "type": "about:blank",
  "title": "Conflito de dados",
  "status": 409,
  "detail": "Já existe um produto com este SKU!"
}
```

Exemplo de validação:

```json
{
  "type": "about:blank",
  "title": "Campo inválido",
  "status": 400,
  "detail": "Um ou mais campos são inválidos.",
  "campos": {
    "sku": "não deve estar em branco"
  }
}
```

Os detalhes e mensagens retornados dependem da exceção e da validação que originaram a resposta.

## Banco de dados

O esquema é gerenciado pelo Flyway, com scripts SQL versionados em `src/main/resources/db/migration`.

Migrations existentes:

| Migration | Responsabilidade |
|---|---|
| `V1__criar_tabelas_base.sql` | Criação das tabelas de produtos, armazéns e clientes. |
| `V2__adicionar_ativo_armazem.sql` | Adiciona o campo de status ativo aos armazéns. |
| `V3__adicionar_ativo_cliente.sql` | Adiciona o campo de status ativo aos clientes. |
| `V4__criar_tabelas_estoque.sql` | Cria as tabelas de estoque e movimentações, com chaves estrangeiras, restrições e índice. |

O Hibernate está configurado com `ddl-auto: validate`, deixando a responsabilidade de evolução do esquema para as migrations do Flyway.

### Modelo de dados atual

```mermaid
erDiagram
    PRODUTO ||--o{ ESTOQUE : possui
    ARMAZEM ||--o{ ESTOQUE : armazena
    ESTOQUE ||--o{ MOVIMENTACAO_ESTOQUE : registra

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
        integer quantidade
        integer quantidade_minima
    }

    MOVIMENTACAO_ESTOQUE {
        bigint id PK
        bigint estoque_id FK
        varchar tipo
        integer quantidade
        integer quantidade_anterior
        integer quantidade_posterior
        varchar motivo
        timestamp criado_em
    }
```

O cadastro de clientes já está implementado, mas ainda não possui relacionamento com pedidos ou movimentações.

## Decisões técnicas e aprendizados

- **Separação em camadas:** controllers, services e repositories possuem responsabilidades distintas, evitando concentrar regras de negócio nos endpoints.
- **DTOs com Records:** os objetos de requisição e resposta são separados das entidades JPA, com validação dos dados de entrada.
- **Spring Data JPA:** utilização de métodos derivados, paginação e consultas personalizadas para recuperar os dados.
- **Flyway:** evolução controlada do esquema do banco por migrations SQL, enquanto o Hibernate valida o mapeamento.
- **BigDecimal:** utilizado para representar valores monetários, evitando problemas de precisão comuns em tipos de ponto flutuante.
- **Desativação lógica:** preserva os registros e permite reativação, em vez de realizar exclusões físicas.
- **Tratamento global de exceções:** centraliza a conversão de erros de aplicação em respostas HTTP.
- **Transações:** utilização de `@Transactional` no registro de movimentações para manter a consistência entre saldo e histórico.
- **Restrições no banco:** uso de chaves estrangeiras, unicidade, verificações de valores e índices para reforçar a integridade dos dados.

## Segurança

O projeto possui Spring Security no classpath e uma configuração que, neste estágio de desenvolvimento, desabilita o CSRF e libera as requisições para todas as rotas (`permitAll`).

**A API ainda não possui autenticação ou autorização de usuários.** Essa configuração é destinada ao desenvolvimento local e não deve ser considerada adequada para exposição em produção.

## Roadmap

- [x] **Fase 0:** estrutura inicial, Docker Compose e conexão com PostgreSQL.
- [x] **Fase 1:** cadastro de produtos, armazéns e clientes, validações, tratamento de erros e Swagger.
- [x] **Fase 2:** controle de estoque por armazém e movimentações de entrada, saída e ajuste.
- [ ] **Fase 3:** pedidos, fluxo de status e entregas.
- [ ] **Fase 4:** autenticação com JWT e perfis de acesso.
- [ ] **Fase 5:** expansão dos relatórios e consultas operacionais.
- [ ] **Fase 6:** ampliação da cobertura de testes automatizados com JUnit e Mockito.
- [ ] **Fase 7:** Dockerfile e integração contínua com GitHub Actions.
- [ ] **Fase 8:** deploy e documentação final.

## Autor

**Mateus dos Santos Araujo**

Tecnólogo em Análise e Desenvolvimento de Sistemas · Desenvolvedor Java

- LinkedIn: [linkedin.com/in/mateus-sanjo](https://www.linkedin.com/in/mateus-sanjo)
- GitHub: [github.com/araujosantos20](https://github.com/araujosantos20)
