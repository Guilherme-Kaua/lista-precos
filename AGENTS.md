# AGENTS.md — lista-precos

Instruções para qualquer agente de IA (e humano) trabalhando neste repositório.
Curto de propósito: regra que importa fica aqui, detalhe fica na issue e em `docs/`.

## O que é o projeto

Sistema de pedidos com retirada presencial para uma loja real, evoluído da
página atual de lista de preços. Cliente consulta o catálogo, monta o pedido,
a loja confere fisicamente, aceita, separa, registra o pagamento presencial e
confirma a retirada com código.

**Regra de desempate: a loja real manda.** Se não ajuda a loja no piloto, não
entra. Portfólio é consequência; versão vendável espera uma segunda loja.

## Estado atual do repositório (não invente o resto)

- Hoje só existe o front em `lista-precos/`: React 19 + Vite, JavaScript, ESLint.
- O back-end Java/Spring Boot + PostgreSQL + Flyway ainda será criado na
  Sprint 1 (CI, modelagem do catálogo, endpoint público). Antes de rodar
  comando de back-end, confira se o módulo e o `pom.xml` já existem e onde.
- Issues e board no GitHub são a fonte do escopo. Sprint 1: #1 CI, #2 catálogo
  com Flyway, #3 endpoint público. Primeiro corte: #15 a #22.

## Como rodar e verificar

Front (existe hoje):

```bash
cd lista-precos
npm install
npm run dev     # desenvolvimento
npm run lint    # precisa passar sem warning
npm run build   # precisa passar
```

Back-end (quando o módulo existir): rode os testes do módulo alterado e o
build completo antes de abrir PR, ex. `./mvnw test`. Se o comando não existir
ainda, diga isso em vez de fingir que testou.

CI: o job do GitHub Actions **precisa se chamar exatamente `build`** — é o
status check exigido pela proteção da branch `main`.

## Regras de negócio que não se negocia

- **Tabaco fora** do catálogo público e de qualquer endpoint/busca pública:
  nem produto, nem preço.
- **Álcool só com aferição de idade definida.** Começa por consulta jurídica
  (#22), não por código. Simulação de idade é só para teste interno; em
  produção, sem aferição real, a compra de álcool fica bloqueada. Não colete
  foto de documento, data de nascimento completa ou biometria sem necessidade
  comprovada.
- **Disponibilidade é manual** (disponível/indisponível), confirmada
  fisicamente pela loja antes de aceitar o pedido. Não crie estoque
  quantitativo, reserva digital nem promessa automática de estoque nesta fase.
- **Produto ≠ apresentação.** Unidade, pacote e caixa são apresentações com
  código, quantidade e preço próprios. Nunca confunda "uma caixa" com
  "uma unidade".
- **Preço por modalidade** (dinheiro, Pix, débito, crédito) aparece claro
  antes do pedido, nunca só no último passo. Acréscimo de cartão é calculado
  numa classe de cálculo com testes, sem entidade nova para isso, e o valor
  aplicado fica guardado no pedido. Seed leva só preço base.
- **Total é calculado no back-end**, a partir do banco, revalidando produto,
  apresentação, preço, disponibilidade e quantidade no envio. O front nunca
  é fonte de preço.
- **Pedido guarda snapshot** de nome, apresentação, quantidade, preço,
  subtotal, acréscimos e total. Mudar preço depois não altera pedido feito.
  Criação de pedido precisa ser idempotente (clique repetido não duplica).
- **Pagamento é presencial e registrado** (forma, valor, troco, quem recebeu,
  quando). Retirada só conclui com o pedido pago. Não integre gateway de
  pagamento sem decisão explícita nova.
- **Login por funcionário** existe para registrar quem fez o quê e quando.
  Esse registro mínimo de auditoria entra no MVP; auditoria completa e
  relatórios são P2.
- **Painel com polling de 5–10s** e botão "ativar som". Sem tempo real
  (WebSocket) sem problema medido.
- Telefone do cliente não aparece em página pública nem em tela sem
  necessidade operacional. Dado pessoal mínimo, para a finalidade informada.

## Como trabalhar aqui

1. Uma issue por vez, tarefa pequena, com critério de aceite. Se a issue
   estiver grande, quebre antes de codar. Issue parada há uma semana é
   quebrada em partes menores ou volta para o backlog.
2. Antes de codar, leia a issue inteira e o código vizinho. Reaproveite o
   padrão existente antes de criar abstração nova.
3. Mudança mínima que resolve a issue. Sem refatorar o que não foi pedido,
   sem trocar stack, sem adicionar dependência sem justificar na PR.
4. Teste junto nos fluxos que dão dinheiro: catálogo sem tabaco, cálculo de
   preço/acréscimo, criação de pedido com snapshot, pagamento, retirada.
   Bug corrigido ganha teste que reproduz o bug.
5. Migration aplicada nunca é editada; crie uma nova. Seed sem tabaco e sem
   dado real de cliente.
6. Segredo só em variável de ambiente. Nunca commite senha, token, chave Pix
   real ou dado pessoal. Exemplo em documentação usa valor fictício óbvio.
7. Autorização mora no back-end e é testada. Esconder botão no front não é
   controle de acesso.
8. Rode lint/build/testes afetados e mostre o resultado real na PR, incluindo
   o que falhou ou não pôde rodar.
9. PR pequena, com o que mudou, por quê, como testou e o que ficou de fora.
   Quem faz merge é o Guilherme, com CI verde.

## O que não fazer

- Não mexer em código de outros projetos (ex.: AlumiGest) a partir daqui.
- Não publicar post, comentar ou enviar mensagem a terceiros por conta deste
  repositório.
- Não inventar requisito, preço, regra fiscal ou regra jurídica. Faltou
  decisão da loja ou da consulta jurídica? Pare e pergunte, registrando a
  dúvida na issue.
- Não aceitar diff que você não sabe explicar. Se a IA gerou e ninguém entende,
  não entra.

## Checklist rápido

Antes de abrir PR, passe por `docs/checklist-desenvolvimento-com-ia.md`.
