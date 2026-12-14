# 🚚 Logística API

API REST para gestão logística, desenvolvida em **Java com Spring Boot**. O sistema controla o cadastro de produtos, armazéns e clientes e é a base para o controle de estoque, pedidos e entregas.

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
- **CRUD de armazéns**
- **CRUD de clientes**, com documento único
- **Desativação em vez de exclusão:** produtos, armazéns e clientes são marcados como inativos, preservando o histórico
- **Validação de dados** de entrada, com respostas de erro claras
- **Tratamento global de erros**, com respostas padronizadas (400, 404 e 409)
- **Paginação** nas listagens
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
git clone https://github.com/araujosantos20/logistica-api.git
cd logistica-api

# 2. Subir o banco de dados PostgreSQL
docker compose up -d

# 3. Rodar a aplicação (Linux/macOS)
./mvnw spring-boot:run

#    No Windows
mvnw.cmd spring-boot:run
```

Ao iniciar, o Flyway cria as tabelas automaticamente. A API fica disponível em `http://localhost:8080`.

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

<!-- Adicione aqui um print do Swagger, por exemplo:
![Swagger UI](docs/swagger.png)
-->

### Endpoints

#### Produtos — `/produtos`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/produtos` | Cadastra um produto |
| `GET` | `/produtos` | Lista produtos (paginado) |
| `GET` | `/produtos/{id}` | Busca um produto pelo id |
| `PUT` | `/produtos/{id}` | Atualiza um produto |
| `DELETE` | `/produtos/{id}` | Desativa um produto |

#### Armazéns — `/armazens`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/armazens` | Cadastra um armazém |
| `GET` | `/armazens` | Lista armazéns (paginado) |
| `GET` | `/armazens/{id}` | Busca um armazém pelo id |
| `GET` | `/armazens/nome/{nome}` | Busca um armazém pelo nome |
| `PUT` | `/armazens/{id}` | Atualiza um armazém |
| `DELETE` | `/armazens/{id}` | Desativa um armazém |

#### Clientes — `/clientes`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente |
| `GET` | `/clientes` | Lista clientes (paginado) |
| `GET` | `/clientes/{id}` | Busca um cliente pelo id |
| `GET` | `/clientes/nome/{nome}` | Busca um cliente pelo nome |
| `PUT` | `/clientes/{id}` | Atualiza um cliente |
| `DELETE` | `/clientes/{id}` | Desativa um cliente |

### Paginação

As listagens aceitam os parâmetros `page`, `size` e `sort`. Exemplo:

```
GET /produtos?page=0&size=10&sort=nome,asc
```

### Respostas de erro

Os erros seguem o formato `ProblemDetail` do Spring:

| Status | Quando acontece |
|---|---|
| `400 Bad Request` | Dados inválidos (campo vazio, formato incorreto) |
| `404 Not Found` | Recurso não encontrado |
| `409 Conflict` | Dado único repetido (ex.: SKU ou documento já cadastrado) |

Exemplo (`409`):

```json
{
  "title": "Conflito de dados",
  "status": 409,
  "detail": "Já existe um produto com este SKU!"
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
```

As relações entre as tabelas (estoque, pedidos e entregas) serão adicionadas nas próximas fases.

## 🧠 Decisões técnicas

- **Flyway para versionar o banco:** o esquema do banco evolui por scripts SQL (`V1`, `V2`, `V3`...), e o Hibernate só valida (`ddl-auto: validate`). Assim, o banco é reproduzível em qualquer máquina e as mudanças ficam no histórico.
- **DTOs com `record`:** a API recebe e devolve objetos próprios, sem expor as entidades do banco diretamente. Isso protege o modelo interno e permite validar a entrada.
- **`BigDecimal` para valores monetários:** evita erros de arredondamento que acontecem com `double`.
- **Desativação em vez de exclusão:** em logística, o histórico importa. Apagar um armazém, produto ou cliente com movimentações quebraria o rastreio, então o registro é apenas marcado como inativo.
- **Tratamento global de erros:** um único `@RestControllerAdvice` converte as exceções do sistema em respostas HTTP padronizadas, mantendo os controllers simples.
- **Camadas separadas:** `controller` (HTTP), `service` (regras de negócio) e `repository` (banco), para facilitar manutenção e testes.
- **Configuração por variáveis de ambiente:** credenciais não ficam fixas no código.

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
- [ ] **Fase 2:** controle de estoque por armazém e movimentações (entrada, saída, ajuste)
- [ ] **Fase 3:** pedidos, fluxo de status e entregas
- [ ] **Fase 4:** autenticação com JWT e perfis de acesso (ADMIN e OPERADOR)
- [ ] **Fase 5:** relatórios e consultas (entregas atrasadas, estoque abaixo do mínimo)
- [ ] **Fase 6:** testes automatizados (JUnit e Mockito)
- [ ] **Fase 7:** Dockerfile e CI com GitHub Actions
- [ ] **Fase 8:** deploy e documentação final

> 🔒 **Segurança:** por enquanto a API está sem autenticação (todas as rotas liberadas), apenas para facilitar o desenvolvimento. A autenticação com JWT entra na Fase 4, antes de qualquer deploy.

## 👤 Autor

**Mateus dos Santos Araujo**
Tecnólogo em Análise e Desenvolvimento de Sistemas · Desenvolvedor Java

- LinkedIn: [linkedin.com/in/mateus-sanjo](https://www.linkedin.com/in/mateus-sanjo)
- GitHub: [github.com/araujosantos20](https://github.com/araujosantos20)