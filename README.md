# StockGuard

API REST para gerenciamento, movimentação e auditoria de estoque desenvolvida com Java 21, Spring Boot, Spring Data JPA, Flyway e PostgreSQL.

## Funcionalidades

- **Categorias (`/categories`)**: cadastro, listagem ordenada, busca por ID, atualização e remoção (bloqueada se houver produtos vinculados).
- **Fornecedores (`/suppliers`)**: cadastro e atualização com validação de CNPJ (com ou sem máscara), normalização para dígitos, listagem, busca por ID e remoção (bloqueada se houver produtos vinculados).
- **Produtos (`/products`)**: cadastro com SKU único, associação a categoria e múltiplos fornecedores, listagem paginada com filtros (`name`, `code`, `categoryId`, `supplierId`, `minPrice`, `maxPrice`, `includeInactive`), busca por ID ou SKU, atualização e remoção (exclusão física sem histórico ou inativação lógica com `deletedAt` quando há movimentações).
- **Movimentações de Estoque (`/stock`)**: registro de entradas e saídas em produtos ativos, validação de saldo disponível, estorno auditável com movimentação compensatória vinculada (`correctedMovementId`) e consulta paginada com filtros.
- **Relatórios (`/reports`)**: alertas de estoque baixo ou zerado (`LOW_STOCK` / `OUT_OF_STOCK`), resumo geral com distribuição por categoria e relatório consolidado de entradas, saídas e produtos mais movimentados por período.
- **Documentação OpenAPI / Swagger**: interface interativa e especificação OpenAPI 3 disponíveis automaticamente.
- **Segurança**: autenticação HTTP Basic configurável para proteger os endpoints da API.
- **Concorrência de estoque**: bloqueio pessimista por produto durante entradas, saídas e estornos.
- **Tratamento Global de Erros**: respostas padronizadas via `ApiErrorResponse` para erros de validação (400), não encontrado (404) e regras de negócio/duplicidade/saldo insuficiente (409).

## Tecnologias

- Java 21
- Spring Boot 4.2.0 (`webmvc`, `data-jpa`, `validation`, `flyway`, `security`)
- PostgreSQL 16 + Flyway
- SpringDoc OpenAPI / Swagger UI (`3.2.1`)
- Guava (`33.8.0-jre`)
- JUnit 5, Mockito, MockMvc e H2 (para testes automatizados)
- Gradle (Wrapper incluído)
- Docker & Docker Compose
- GitHub Actions CI

## Principais Endpoints

| Recurso | Método | Caminho | Descrição |
| --- | --- | --- | --- |
| Categorias | `POST` | `/categories` | Cadastrar categoria |
| Categorias | `GET` | `/categories` | Listar categorias |
| Categorias | `GET` | `/categories/{id}` | Buscar categoria por ID |
| Categorias | `PUT` | `/categories/{id}` | Atualizar categoria |
| Categorias | `DELETE` | `/categories/{id}` | Remover categoria |
| Fornecedores | `POST` | `/suppliers` | Cadastrar fornecedor |
| Fornecedores | `GET` | `/suppliers` | Listar fornecedores |
| Fornecedores | `GET` | `/suppliers/{id}` | Buscar fornecedor por ID |
| Fornecedores | `PUT` | `/suppliers/{id}` | Atualizar fornecedor |
| Fornecedores | `DELETE` | `/suppliers/{id}` | Remover fornecedor |
| Produtos | `POST` | `/products` | Cadastrar produto |
| Produtos | `GET` | `/products` | Listar produtos com filtros e paginação |
| Produtos | `GET` | `/products/{id}` | Buscar produto por ID |
| Produtos | `GET` | `/products/code/{code}` | Buscar produto por código SKU |
| Produtos | `PUT` | `/products/{id}` | Atualizar produto |
| Produtos | `DELETE` | `/products/{id}` | Remover ou inativar produto |
| Estoque | `POST` | `/stock/entries` | Registrar entrada de estoque |
| Estoque | `POST` | `/stock/exits` | Registrar saída de estoque |
| Estoque | `POST` | `/stock/movements/{id}/reverse` | Estornar movimentação |
| Estoque | `GET` | `/stock/movements` | Listar movimentações com filtros |
| Estoque | `GET` | `/stock/movements/{id}` | Buscar movimentação por ID |
| Estoque | `GET` | `/stock/products/{productId}/movements` | Histórico de movimentações do produto |
| Relatórios | `GET` | `/reports/stock-alerts` | Alertas de estoque baixo ou zerado |
| Relatórios | `GET` | `/reports/stock-summary` | Resumo geral do estoque |
| Relatórios | `GET` | `/reports/movements` | Relatório de movimentações por período |

## Como Executar

### 1. Com Docker Compose (recomendado)

```bash
docker compose up --build
```

A API ficará disponível em `http://localhost:8080` e o PostgreSQL na porta `5432`.
O frontend ficará disponível em `http://localhost:5173`.

O acesso à API usa HTTP Basic. Para Docker Compose, defina `APP_SECURITY_USERNAME` e `APP_SECURITY_PASSWORD` no ambiente antes de subir o projeto; os valores de demonstração são `stockguard` / `stockguard` e devem ser substituídos fora do ambiente local.
Em ambientes publicados, use HTTPS por meio de um proxy reverso; HTTP Basic não protege credenciais em trânsito sem TLS.

### 2. Localmente com Gradle

Garanta um banco PostgreSQL ativo (por padrão em `jdbc:postgresql://localhost:5432/stockguard`, usuário e senha `stockguard`, configuráveis via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`):

```bash
./gradlew bootRun
```

Por padrão, a API exige HTTP Basic. Configure `APP_SECURITY_USERNAME` e `APP_SECURITY_PASSWORD`; os mesmos dados serão solicitados pela interface web.

### 3. Frontend local

```bash
cd frontend
npm install
npm run dev
```

O frontend ficará disponível em `http://localhost:5173`.

### Documentação Swagger / OpenAPI

Com a aplicação em execução:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Testes

Os testes automatizados utilizam JUnit 5, Mockito, MockMvc e H2 em modo PostgreSQL com validação da migration Flyway:

```bash
./gradlew test
```

No frontend:

```bash
cd frontend
npm test
npm run build
```
