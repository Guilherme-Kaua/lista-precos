# Registro de Decisões Arquiteturais e de Produto (ADRs)

Registro curto das decisões técnicas e comerciais já fechadas no `lista-precos`. O objetivo é evitar que pessoas ou agentes de IA reabram debates já resolvidos sem conhecer o contexto e as restrições do piloto.

> **Regra de desempate do projeto:** a loja real manda. Se uma decisão não ajuda a operar o piloto com segurança e simplicidade (dentro da capacidade real de **3h45/semana**), ela não entra.

## Índice

| ID | Decisão | Status |
| :---: | :--- | :---: |
| [ADR-001](#adr-001--monólito-spring-boot-35--postgresql--flyway-em-vez-de-baas) | Monólito Spring Boot 3.5 + PostgreSQL + Flyway em vez de BaaS | Aceita |
| [ADR-002](#adr-002--separação-entre-produto-apresentação-e-preço-em-numeric102) | Separação entre produto, apresentação e preço em `NUMERIC(10,2)` | Aceita |
| [ADR-003](#adr-003--disponibilidade-manual-sem-estoque-quantitativo-no-mvp) | Disponibilidade manual sem estoque quantitativo no MVP | Aceita |
| [ADR-004](#adr-004--tabaco-fora-do-público-e-álcool-condicionado-à-consulta-jurídica-22) | Tabaco fora do público e álcool condicionado à consulta jurídica (`#22`) | Aceita |
| [ADR-005](#adr-005--pagamento-presencial-registrado-sem-gateway-online-no-piloto) | Pagamento presencial registrado sem gateway online no piloto | Aceita |
| [ADR-006](#adr-006--painel-operacional-com-polling-510s-e-botão-ativar-som-sem-websocket) | Painel operacional com polling (5–10s) e botão "ativar som" (sem WebSocket) | Aceita |
| [ADR-007](#adr-007--unificação-de-aceito--em_preparacao-e-modelo-enxuto-de-9-tabelas) | Unificação de `ACEITO` + `EM_PREPARACAO` e modelo enxuto de 9 tabelas | Aceita |
| [ADR-008](#adr-008--fonte-única-de-preços-e-pausa-da-34-até-validação-com-a-loja) | Fonte única de preços e pausa da `#34` até validação com a loja | Aceita |
| [ADR-009](#adr-009--readme-auto-atualizável-por-badges-nativos-sem-gerador-de-svg) | README auto-atualizável por badges nativos (sem gerador de SVG) | Aceita |
| [ADR-010](#adr-010--planejamento-por-capacidade-real-3h45semana-e-corte-de-p2-especulativo) | Planejamento por capacidade real (`3h45/semana`) e corte de P2 especulativo | Aceita |

---

### ADR-001 — Monólito Spring Boot 3.5 + PostgreSQL + Flyway em vez de BaaS
- **Status:** Aceita (Sprint 1 — PR `#29`)
- **Contexto:** O sistema precisa garantir regras de negócio sensíveis fora do alcance do cliente (bloqueio de tabaco, cálculo confiável de total, snapshot imutável de pedido, idempotência e controle de acesso por funcionário), além de manter portabilidade e cobertura automatizada na CI.
- **Decisão:** Adotar monólito modular em Java 21 + Spring Boot 3.5 + PostgreSQL 16 com schema versionado exclusivamente via Flyway (`ddl-auto: validate`), em vez de depender de BaaS (ex.: Supabase) ou regras no front-end.
- **Consequências:** Autorização e cálculo ficam centralizados e testáveis contra PostgreSQL real na CI; exige hospedagem HTTPS própria do back-end e rotina de backup (`#43`).

---

### ADR-002 — Separação entre produto, apresentação e preço em `NUMERIC(10,2)`
- **Status:** Aceita (Sprint 1 — PR `#29`, migration `V1`)
- **Contexto:** Na operação real da loja, o mesmo produto é vendido por unidade, pacote ou caixa, cada um com código, quantidade e tabela de preços própria por modalidade de pagamento.
- **Decisão:** Modelar `produto`, `apresentacao` (`UNIDADE`, `PACOTE`, `CAIXA`, com `fator_conversao > 0`) e `preco` (`DINHEIRO`, `PIX`, `DEBITO`, `CREDITO`, valor em `NUMERIC(10,2)` / `BigDecimal`) como tabelas separadas com constraints `UNIQUE` e `CHECK`.
- **Consequências:** Elimina ambiguidade operacional ("1 caixa" nunca se confunde com "1 unidade") e impede erros de arredondamento de ponto flutuante.

---

### ADR-003 — Disponibilidade manual sem estoque quantitativo no MVP
- **Status:** Aceita ([PRD](PRD.md) — validado na Auditoria 10X)
- **Contexto:** A loja vende presencialmente no balcão em paralelo ao catálogo online e não possui ERP/PDV integrado ao sistema. Manter saldo numérico sem integração geraria divergência imediata e pedidos confirmados sem mercadoria física.
- **Decisão:** Usar apenas disponibilidade manual (`DISPONIVEL` / `INDISPONIVEL`), com conferência física obrigatória pela loja antes de aceitar cada pedido. Não criar estoque quantitativo nem reserva digital no MVP.
- **Consequências:** Fluxo fiel à realidade da loja e menos bugs de concorrência; se a loja precisar de controle de estoque no futuro, será decisão nova com integração real.

---

### ADR-004 — Tabaco fora do público e álcool condicionado à consulta jurídica (`#22`)
- **Status:** Aceita (Sprint 1 PR `#30`, Sprint 2 PR `#48` / `#42`)
- **Contexto:** Produtos de tabaco têm restrição severa de exposição/oferta digital; bebidas alcoólicas exigem aferição de idade compatível com a legislação sem expor a loja a risco jurídico ou coleta abusiva de dados (LGPD).
- **Decisão:** Excluir `TABACO` de todo endpoint, busca, categoria, seed de desenvolvimento e interface pública. Manter compra de `ALCOOL` bloqueada em produção até conclusão da consulta jurídica (`#22`), proibindo coleta de foto de documento, data de nascimento completa ou biometria sem necessidade comprovada.
- **Consequências:** Reduz exposição legal imediatamente (PR `#48` já removeu tabaco e GA4 da produção); definição final de álcool depende de resposta externa registrada na `#22`.

---

### ADR-005 — Pagamento presencial registrado sem gateway online no piloto
- **Status:** Aceita ([PRD](PRD.md) — validado na Auditoria 10X)
- **Contexto:** Integrar gateway online ou maquininha (Point Smart 2) acrescenta taxas, conciliação, estorno, webhooks e requisitos de conformidade que atrasariam o piloto sem resolver a dor principal da loja.
- **Decisão:** Todo pagamento no piloto é presencial no balcão e registrado no painel (`forma`, `valor`, `troco`, `quem recebeu`, `quando`). A retirada só é concluída com o pedido `PAGO`.
- **Consequências:** Entrega mais rápida e segura para a loja real; gateway online só entra após demanda comprovada pós-piloto.

---

### ADR-006 — Painel operacional com polling (5–10s) e botão "ativar som" (sem WebSocket)
- **Status:** Aceita ([PRD](PRD.md) — `AGENTS.md`)
- **Contexto:** O volume de pedidos simultâneos de uma única loja física no piloto não justifica manter conexões persistentes bidirecionais (WebSocket/SSE), reconexão e infraestrutura stateful.
- **Decisão:** Atualizar o painel operacional por polling HTTP simples a cada 5–10 segundos, com botão explícito "ativar som" para respeitar políticas de autoplay dos navegadores.
- **Consequências:** Infraestrutura stateless, mais fácil de hospedar e depurar; tempo real só será avaliado se houver gargalo medido em produção.

---

### ADR-007 — Unificação de `ACEITO` + `EM_PREPARACAO` e modelo enxuto de 9 tabelas
- **Status:** Aceita (Auditoria 10X — PR `#40`, PRD v1.1)
- **Contexto:** Na rotina do balcão, aceitar o pedido já significa começar a separar os itens; exigir dois cliques separados (`ACEITO` → `EM_PREPARACAO`) adicionava fricção. Além disso, o modelo conceitual original com 13 entidades fragmentava dados simples do pedido.
- **Decisão:** Unificar `ACEITO` e `EM_PREPARACAO` em `EM_PREPARACAO` (preservando cada ação com autor e timestamp em `evento_pedido`) e reduzir o modelo alvo de 13 entidades para 9 tabelas (`categoria`, `produto`, `apresentacao`, `preco`, `funcionario`, `pedido`, `item_pedido`, `pagamento_pedido`, `evento_pedido`; `verificacao_idade` apenas se exigida pela `#22`).
- **Consequências:** Menos cliques no painel, menos migrations e menor superfície de manutenção sem perda de rastreabilidade.

---

### ADR-008 — Fonte única de preços e pausa da `#34` até validação com a loja
- **Status:** Aceita (Auditoria 10X — issue `#34`, PR `#40`)
- **Contexto:** O catálogo original tinha preços diferenciados por modalidade e regras informais de acréscimo de cartão por item/produto. Implementar uma classe de acréscimo antes de validar a regra comercial criava risco real de **cobrança dupla** e de lógica frágil baseada em substring de nome de produto.
- **Decisão:** Pausar a implementação da `#34` até a loja validar **5–8 carrinhos reais** documentados. Fixar a divisão de responsabilidades:
  - Preço por produto/apresentação, por modalidade e acréscimo específico de item (quando confirmado) ficam na tabela `preco`.
  - Acréscimo sobre o pedido inteiro só entra no motor de pedidos se explicitamente confirmado pela loja.
  - É proibido cobrar o mesmo acréscimo duas vezes ou codificar regras por substring de nome de produto em Java.
- **Consequências:** Evita retrabalho e erro financeiro em produção; libera a `#34` apenas com casos de teste aprovados pela loja.

---

### ADR-009 — README auto-atualizável por badges nativos (sem gerador de SVG)
- **Status:** Aceita (Auditoria 10X — PR `#40`, encerramento da PR `#41`)
- **Contexto:** Uma abordagem inicial propôs ~340 linhas de script JavaScript customizado para gerar SVGs de status e gatilhos extras de `issues`/`milestone`/`workflow_run` no workflow de deploy do GitHub Pages.
- **Decisão:** Descartar o gerador próprio de SVG e manter `.github/workflows/deploy-pages.yml` intacto. Usar apenas badges nativos ao vivo (GitHub Actions, SonarQube Cloud e Shields.io para Milestones/Issues/Commits) combinados com Mermaid e screenshots reais.
- **Consequências:** Zero código extra para manter, sem commits automáticos ruidosos nem acoplamento do deploy de produção a eventos de issue.

---

### ADR-010 — Planejamento por capacidade real (`3h45/semana`) e corte de P2 especulativo
- **Status:** Aceita (Auditoria 10X — PR `#40`, Milestones Sprints 2 e 3)
- **Contexto:** Classificar quase todo o backlog como `P0` e agrupar 4 épicos na mesma sprint excedia amplamente a capacidade real de `3h45/semana`, gerando tarefas paradas e risco de abandono.
- **Decisão:** Tratar `3h45/semana` como limite rígido de planejamento (Sprint 2 enxuta apenas com `#42`, `#22`, PR `#40` e `#43`; Sprint 3 com integração API e motor de pedidos; demais itens de operação como `P1`) e retirar do planejamento ativo itens especulativos de P2 (Point Smart 2, gateway online, WhatsApp Business API, marketing/campanhas, CRM, estoque quantitativo, kits/ofertas e multi-loja/SaaS).
- **Consequências:** Caminho crítico claro até um piloto real operando na loja; ideias futuras ficam registradas no histórico sem competir com o essencial.
