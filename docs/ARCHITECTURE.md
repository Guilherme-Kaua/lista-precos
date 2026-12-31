# Arquitetura Técnica — `lista-precos`

> **Escopo deste documento:** descreve o **estado real implementado em `main`** (pós-Sprint 1 e limpeza de produção `#42`) e sinaliza explicitamente o que ainda está planejado para as próximas sprints. Não trate itens marcados como *planejados* como se já estivessem em produção.

---

## 1. Visão Geral dos Módulos

O repositório segue uma estrutura de monorepo enxuto com dois módulos de aplicação, pipeline de CI/CD e documentação de produto/engenharia:

```text
lista-precos/
├── lista-precos/      # Front-end web (React 19 + Vite + ESLint + node --test)
├── backend/           # API REST (Java 21 + Spring Boot 3.5 + JPA + Flyway + PostgreSQL)
├── .github/
│   ├── workflows/     # CI (PostgreSQL 16 + SonarCloud) e Deploy GitHub Pages
│   └── scripts/       # Relatório visual consolidado no PR
├── docs/              # PRD, arquitetura, ADRs, checklist de IA e screenshots
└── AGENTS.md          # Contexto compacto e regras operacionais
```

### Arquitetura Atual vs. Integração Planejada

```mermaid
flowchart LR
    subgraph Atual["Em produção / implementado hoje"]
        direction TB
        U["📱 Cliente (navegador)"] --> GH["🌐 GitHub Pages<br/>lista-precos/ (React 19 + Vite)<br/>Catálogo estático sem tabaco/GA4"]
        API["☕ API Spring Boot 3.5<br/>GET /api/v1/catalogo*<br/>(pronta em backend/)"] <--> DB[("🐘 PostgreSQL 16<br/>Flyway V1 + seed dev V2")]
    end

    subgraph Proximo["Planejado — Sprint 2 (#43) e Sprint 3 (#15, #17, #44)"]
        direction TB
        GH -. "HTTPS + CORS (#43 / #15)" .-> API
        API -. "Pedidos, snapshot e token (#17 / #44)" .-> DB
    end
```

---

## 2. Front-end (`lista-precos/`)

- **Stack:** React `19.2`, Vite `8.0`, JavaScript (ESM), ESLint `10` (`--max-warnings 0`) e testes nativos via `node --test`.
- **Arquivos principais:**
  - `lista-precos/src/main.jsx`: ponto de entrada React.
  - `lista-precos/src/App.jsx`: catálogo mobile-first com filtro por categoria, busca textual, preços por apresentação (unidade/caixa) e modalidade de pagamento — já sem tabaco e sem Google Analytics (`#42`).
  - `lista-precos/src/index.css`: estilos globais mínimos.
  - `lista-precos/src/app.test.js`: testes automatizados validando ausência de tabaco, ausência de GA4 e integridade dos metadados estáticos.
- **Estado atual:** publicado automaticamente no GitHub Pages via `.github/workflows/deploy-pages.yml` a cada push em `main`, ainda consumindo dados locais.
- **Próximo passo (`#15`/`#31`/`#32` — Sprint 3):** após o deploy HTTPS do back-end (`#43`), o front passará a consumir `GET /api/v1/catalogo` com CORS restrito.

---

## 3. Back-end (`backend/`)

- **Stack:** Java `21`, Spring Boot `3.5.16`, Spring Web, Spring Data JPA, Bean Validation, Flyway (`flyway-core` + `flyway-database-postgresql`), driver PostgreSQL e JaCoCo `0.8.13`.
- **Configuração-chave (`application.yml`):**
  - `spring.jpa.open-in-view: false` (evita consultas lazy implícitas durante serialização HTTP).
  - `spring.jpa.hibernate.ddl-auto: validate` (Hibernate apenas valida o schema; **Flyway é a única fonte de DDL**).
  - Credenciais exclusivamente por variáveis de ambiente (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

### Camadas e Pacotes (`com.listaprecos.catalogo`)

| Pacote | Componentes atuais | Responsabilidade |
| :--- | :--- | :--- |
| `controller` | `CatalogoPublicoController` | Expõe rotas HTTP `/api/v1/catalogo*`, faz binding de query/path params e retorna `200`/`404`. Sem regra de negócio. |
| `service` | `CatalogoPublicoService` | Aplica regras de negócio públicas: bloqueia qualquer item com `RestricaoRegulamentar.TABACO`, filtra categorias/busca, ordena apresentações/modalidades e converte entidades para DTOs. |
| `repository` | `CategoriaRepository`, `ProdutoRepository`, `ApresentacaoRepository`, `PrecoRepository` | Consultas Spring Data JPA ao banco relacional. |
| `model` | Entidades `Categoria`, `Produto`, `Apresentacao`, `Preco` e enums `DisponibilidadeProduto`, `RestricaoRegulamentar`, `TipoApresentacao`, `ModalidadePagamento` | Mapeamento JPA validado contra o schema Flyway. |
| `dto` | Records imutáveis (`CatalogoPublicoResponse`, `CategoriaPublicaResponse`, `ProdutoPublicoResponse`, `ApresentacaoPublicaResponse`, `PrecoModalidadeResponse`) | Contrato de serialização JSON desacoplado das entidades JPA. |

### Endpoints Públicos Implementados

| Método | Rota | Parâmetros | Comportamento |
| :---: | :--- | :--- | :--- |
| `GET` | `/api/v1/catalogo` | `?categoria=<codigo>&busca=<termo>` (opcionais) | Lista categorias ativas e produtos públicos com apresentações, disponibilidade manual e preços por modalidade. Exclui `TABACO`. |
| `GET` | `/api/v1/catalogo/categorias` | — | Lista categorias ativas com produtos públicos visíveis (exclui `TABACO`). |
| `GET` | `/api/v1/catalogo/produtos/{id}` | `id` (`Long`) | Retorna o detalhe do produto público ou `404 Not Found` para produto inexistente, inativo ou de tabaco. |

*(Contratos detalhados de escrita — pedidos, token público e painel — entrarão em `docs/API.md` na Sprint 3.)*

---

## 4. Modelo de Dados Real (Migrations `V1` e `V2`)

O diagrama abaixo representa **exclusivamente** as 4 tabelas que existem hoje em `backend/src/main/resources/db/migration/V1__create_catalog_tables.sql`:

```mermaid
erDiagram
    categoria ||--o{ produto : "agrupa"
    produto ||--o{ apresentacao : "possui"
    apresentacao ||--o{ preco : "define"

    categoria {
        BIGINT id PK
        VARCHAR_60 codigo UK "NOT NULL"
        VARCHAR_120 nome "NOT NULL"
        VARCHAR_255 subtitulo
        INTEGER ordem_exibicao "DEFAULT 0"
        BOOLEAN ativa "DEFAULT TRUE"
        TIMESTAMPTZ criado_em
        TIMESTAMPTZ atualizado_em
    }

    produto {
        BIGINT id PK
        BIGINT categoria_id FK "NOT NULL"
        VARCHAR_160 nome "NOT NULL"
        VARCHAR_500 descricao
        VARCHAR_500 imagem_url
        VARCHAR_20 disponibilidade "DISPONIVEL | INDISPONIVEL"
        VARCHAR_20 restricao_regulamentar "NENHUMA | ALCOOL | TABACO"
        BOOLEAN ativo "DEFAULT TRUE"
        TIMESTAMPTZ criado_em
        TIMESTAMPTZ atualizado_em
    }

    apresentacao {
        BIGINT id PK
        BIGINT produto_id FK "NOT NULL"
        VARCHAR_80 codigo UK "NOT NULL"
        VARCHAR_20 tipo "UNIDADE | PACOTE | CAIXA"
        VARCHAR_80 rotulo "NOT NULL"
        INTEGER fator_conversao "CHECK > 0"
        BOOLEAN ativa "DEFAULT TRUE"
        TIMESTAMPTZ criado_em
        TIMESTAMPTZ atualizado_em
    }

    preco {
        BIGINT id PK
        BIGINT apresentacao_id FK "NOT NULL"
        VARCHAR_20 modalidade_pagamento "DINHEIRO | PIX | DEBITO | CREDITO"
        NUMERIC_10_2 valor "CHECK >= 0"
        TIMESTAMPTZ criado_em
        TIMESTAMPTZ atualizado_em
    }
```

### Garantias de Integridade no Banco (`V1`)

- **Chaves únicas:** `uk_categoria_codigo` (`categoria.codigo`), `uk_apresentacao_codigo` (`apresentacao.codigo`) e `uk_preco_apresentacao_modalidade` (`apresentacao_id`, `modalidade_pagamento`).
- **Constraints `CHECK`:** restringem `disponibilidade` (`DISPONIVEL`, `INDISPONIVEL`), `restricao_regulamentar` (`NENHUMA`, `ALCOOL`, `TABACO`), `tipo` (`UNIDADE`, `PACOTE`, `CAIXA`), `fator_conversao > 0`, `modalidade_pagamento` (`DINHEIRO`, `PIX`, `DEBITO`, `CREDITO`) e `valor >= 0`.
- **Precisão monetária:** valores financeiros usam `NUMERIC(10, 2)` no banco e `BigDecimal` em Java (nunca `float`/`double`).
- **Índices:** criados em `produto(categoria_id)`, `produto(disponibilidade)`, `produto(restricao_regulamentar)`, `apresentacao(produto_id)` e `preco(apresentacao_id)`.

### Estratégia de Migrations e Seed (Flyway)

- **Default / Produção (`application.yml`):** `spring.flyway.locations: classpath:db/migration` — roda apenas DDL versionado (`V1` atualmente).
- **Perfil `dev` (`application-dev.yml`):** `classpath:db/migration,classpath:db/seed` — acrescenta `V2__seed_dev_catalog.sql` com massa de desenvolvimento **sem tabaco** e **sem dados reais de clientes**.
- **Regra imutável:** migration já aplicada nunca é editada; toda evolução entra em nova versão (`V3+`).

> **Evolução planejada:** as 5 tabelas de operação definidas no [PRD](PRD.md) (`funcionario`, `pedido`, `item_pedido`, `pagamento_pedido`, `evento_pedido`) entram a partir da `V3` (Sprint 3+). Quando forem criadas, esta seção poderá ser desmembrada em `docs/DATABASE.md`.

---

## 5. Jornada Alvo do Pedido *(Planejado — Sprint 3 e P1)*

Ciclo de estados aprovado no [PRD v1.1](PRD.md) (com `ACEITO` e `EM_PREPARACAO` unificados e histórico gravado em `evento_pedido`):

```mermaid
flowchart TD
    A["Cliente monta carrinho e envia pedido"] --> B["AGUARDANDO_ACEITE"]
    B --> C{"Loja confere fisicamente<br/>e aceita?"}
    C -- "Não" --> R["RECUSADO"]
    C -- "Sim" --> D["EM_PREPARACAO"]
    D --> E["PRONTO_PARA_RETIRADA"]
    D -. "Cancelamento com motivo" .-> X["CANCELADO"]
    E -. "Cancelamento com motivo" .-> X
    E --> F["Pagamento presencial registrado (PAGO)<br/>+ conferência do código de retirada"]
    F --> G["RETIRADO"]
```

---

## 6. Testes, CI e Deploy

### Estratégia de Testes

| Módulo | Ferramentas | Suíte atual | Banco de dados nos testes |
| :--- | :--- | :--- | :--- |
| **Front-end** (`lista-precos/`) | ESLint + `node --test` + `vite build` | `src/app.test.js` (4 testes: sem tabaco, sem GA4, manifest e título) | N/A |
| **Back-end** (`backend/`) | JUnit 5 + Spring Boot Test + MockMvc + JaCoCo | 5 classes em `com.listaprecos.catalogo` (`CatalogoMigrationTest`, `CatalogoDevSeedTest`, `CatalogoDominioTest`, `CatalogoModelRepositoryTest`, `CatalogoPublicoControllerTest`) | Local: H2 em modo PostgreSQL (`application-test.yml`). CI: `postgres:16-alpine` real via `TEST_DB_URL`. |

### Pipeline CI/CD (`.github/workflows/`)

- **`ci.yml`** (executa em `push` para `main` e `pull_request`):
  1. **`build`** *(status check obrigatório na `main`)*: sobe container `postgres:16-alpine`, executa `npm ci`, `npm run lint`, `npm test` (com JUnit XML), `npm run build` e `./mvnw -B verify` (Flyway + testes + JaCoCo).
  2. **`SonarQube Cloud`** *(Quality Gate `SonarCloud Code Analysis` obrigatório na `main`)*: analisa front e back consumindo os artefatos compilados e `jacoco.xml`.
  3. **`Relatório Visual no PR`**: publica/atualiza comentário consolidado com resultados do build, testes, cobertura e SonarQube via `.github/scripts/generate-ci-report.cjs`.
- **`deploy-pages.yml`**: publica `lista-precos/dist` no GitHub Pages a cada push na `main`.
- **Deploy do back-end (`#43`):** o runbook real de infraestrutura, variáveis de ambiente, HTTPS, CORS, backup e restauração do PostgreSQL será criado em `docs/DEPLOYMENT.md` na entrega da issue `#43`.
