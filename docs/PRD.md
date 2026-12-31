# PRD — lista-precos: sistema de pedidos com retirada presencial

| Campo | Valor |
| --- | --- |
| Versão | 1.1 |
| Data | 31/12/2026 |
| Status | Vigente para o desenvolvimento do MVP e do piloto |
| Product Owner e desenvolvedor | Guilherme |
| Scrum Master | Liz |
| Repositório | `Guilherme-Kaua/lista-precos` |

Este documento consolida a especificação original de 25/12/2026, o backlog
revisado v2.1 (50 itens) e as decisões v2.2 de 26/12/2026. Quando houver
conflito entre este PRD e documentos anteriores, **vale este PRD**. Em
especial, ficam superadas as ideias iniciais de estoque quantitativo com
reserva, Pix online no MVP e notificação automática por WhatsApp no MVP:
o primeiro lançamento é mais enxuto e depende do que a operação da loja
consegue sustentar com dados confiáveis.

As issues do GitHub e o board são a fonte do escopo executável de cada
sprint. Este PRD é a fonte do **produto**: problema, escopo, regras e
critérios de lançamento. Detalhe de implementação fica na issue.

> Numeração: neste documento, `#n` é issue do GitHub. Os itens do backlog
> v2.1 são citados como "backlog item n", porque as duas numerações não
> coincidem.

## 1. Visão e problema

Hoje o `lista-precos` é uma página React/Vite de consulta de preços da
loja, organizada por categorias, com busca e preços por unidade, caixa e
cartão. Ela responde "quanto custa?", mas não fecha a venda: o cliente
ainda precisa ir à loja, perguntar se tem, esperar a separação e pagar no
balcão como qualquer compra avulsa.

A evolução é transformar a lista em **sistema de pedidos antecipados para
retirada presencial**:

> O cliente consulta o catálogo, monta o pedido pelo celular, a loja
> confere fisicamente, aceita, separa, registra o pagamento presencial e
> entrega na retirada mediante código.

**Regra de desempate de todo o produto: a loja real manda.** Se uma
funcionalidade não ajuda a loja no piloto, ela não entra. Portfólio é
consequência de um sistema em uso; a versão vendável para outras lojas só
é considerada quando aparecer uma segunda loja interessada.

## 2. Objetivos

1. Permitir que o cliente monte e envie um pedido de retirada sem criar
   conta, vendo preço final por forma de pagamento antes de enviar.
2. Dar à loja um painel único para receber, aceitar ou recusar, separar,
   cobrar presencialmente e entregar pedidos, sem depender de WhatsApp
   ou de integração externa.
3. Fazer o total do site bater com o total do balcão, incluindo preços
   por apresentação e por modalidade e os acréscimos de cartão da loja.
4. Operar dentro das regras aplicáveis a tabaco, álcool, preço por
   modalidade, privacidade e processo fiscal, com validação profissional
   antes do piloto com clientes reais.
5. Registrar quem fez o quê e quando nas operações internas, desde o MVP,
   porque esse histórico não se recupera depois.

### Não-objetivos do MVP

- Pagamento online (Pix ou cartão) e gateway de pagamento.
- Estoque quantitativo, reserva digital, baixa automática e expiração de
  reserva.
- Sincronização das vendas do balcão com o sistema.
- WhatsApp automático, campanhas, CRM, cupons, kits e segmentação.
- Entrega em domicílio e retirada por terceiros.
- Multi-loja / SaaS e relatórios gerenciais avançados.
- Integração automática com a maquininha Point.

Esses itens estão no backlog como P1/P2 (seção 13) e não bloqueiam o
piloto.

### Como saberemos que está funcionando

Sem metas inventadas antes de existir operação: nas primeiras semanas do
piloto, medir e revisar com a loja —

- pedidos enviados, aceitos, recusados, cancelados e retirados por semana;
- tempo entre envio, aceite e "pronto para retirada";
- motivos de recusa/cancelamento e itens que mais faltam na conferência;
- divergências entre total do pedido e valor cobrado no balcão (meta de
  operação: nenhuma sem explicação registrada);
- pedidos pagos e não retirados;
- uso do link de acompanhamento pelo cliente.

A decisão de ampliar escopo (P1/P2) nasce desses números e da dor real da
loja, não de lista de funcionalidades.

## 3. Usuários

### Cliente

- Não cria conta nem senha. Informa **nome e telefone** só no fechamento,
  para a loja poder ligar em caso de falta, substituição ou dúvida.
- Acessa majoritariamente pelo celular, por link ou QR Code da loja.
- Precisa entender, sem ajuda: preço por forma de pagamento, que enviar
  o pedido não é o mesmo que a loja aceitar, e como acompanhar e retirar.

### Funcionário da loja

- Tem **login individual** — sem conta compartilhada — porque cada
  operação precisa ficar ligada a uma pessoa.
- Confere fisicamente itens e quantidades antes de aceitar, separa o
  pedido, registra o pagamento presencial e confere código e idade na
  retirada.
- Trabalha no painel em computador ou celular, em ambiente de loja: tela
  legível, ação perigosa longe de ação comum, alerta sonoro de pedido novo.

### Responsável pela loja (administrador)

- Mantém produtos, apresentações, preços e disponibilidade sem editar
  código nem acessar o banco.
- Decide regras comerciais (preços, acréscimos, exceções) e valida os
  pontos jurídico e fiscal com os profissionais responsáveis.

Retirada por terceiro autorizado é P1 (backlog item 27) e fica fora do
MVP.

## 4. Escopo em camadas

### 4.1 Primeiro corte (teste interno)

O menor fluxo ponta a ponta, testado internamente antes das exigências de
lançamento. É o que as issues do GitHub #15–#22 detalham, sobre a fundação
da Sprint 1 (#1–#3):

```text
catálogo sem tabaco
  → carrinho
  → pedido (snapshot + cálculo no back-end)
  → login por funcionário + painel (polling 5–10s, alerta sonoro)
  → pagamento presencial registrado (forma, valor, quem recebeu)
  → retirada com código (só conclui com pedido PAGO)
```

No teste interno, a aferição de idade para álcool continua **simulada**.
Simulação em produção é proibida (seção 12).

### 4.2 MVP do piloto (P0)

Os 25 itens P0 do backlog v2.1, com os ajustes da v2.2 (contagem final:
**25 P0, 10 P1, 15 P2**). Inclui, além do primeiro corte: apresentações e
matriz de preços completa, categorias e busca, acompanhamento por link
protegido, cancelamento manual com motivo e registro de devolução,
condições do pedido e aviso de privacidade, segurança mínima com backup
restaurável e testes do fluxo completo, e os requisitos de lançamento
(aferição real de idade, processo fiscal).

### 4.3 Fora do MVP

Ver não-objetivos (seção 2) e roadmap P1/P2 (seção 13).

## 5. Fluxos principais

### 5.1 Cliente

1. Abre o catálogo pelo link/QR Code da loja.
2. Navega por categorias ou busca por nome. Vê produto, apresentação
   (unidade/pacote/caixa), preços por modalidade e disponibilidade
   manual (disponível/indisponível), com aviso de que a disponibilidade
   será confirmada pela loja.
3. Monta o carrinho: adiciona, remove e ajusta quantidades por
   apresentação. Linhas repetidas da mesma apresentação consolidam.
4. Escolhe a forma de pagamento presencial (dinheiro, Pix ou cartão) e vê
   o total recalculado, com acréscimo em linha própria quando houver.
5. Informa nome e telefone, lê as condições (pedido depende de aceite,
   retirada presencial, a loja pode ligar) e envia.
6. Recebe confirmação com **link de acompanhamento protegido** e, quando
   o pedido estiver pronto, o **código de retirada**.
7. Na loja, informa o código, paga presencialmente (se ainda não pagou),
   apresenta documento se houver bebida alcoólica e retira.

Produto de tabaco nunca aparece em nenhuma etapa pública: nem no
catálogo, nem na busca, nem em categoria, link ou endpoint público.

### 5.2 Loja

1. Funcionário entra com login individual e deixa o painel aberto, com
   som ativado pelo botão "ativar som".
2. Pedido novo aparece por polling em até 10 segundos, com alerta sonoro.
3. Funcionário confere fisicamente cada item e quantidade **antes** de
   aceitar. Se faltar algo, liga para o cliente e só altera o pedido
   (remoção/substituição com recálculo) com concordância explícita dele,
   registrada no pedido. Sem contato, não altera.
4. Aceita ou recusa com motivo. Ao aceitar, separa os itens em local
   físico definido, para não serem vendidos de novo no balcão, e marca
   "pronto para retirada" usando o checklist do painel.
5. No balcão, registra o pagamento presencial: forma, valor, troco quando
   houver, quem recebeu e quando. Pix só é confirmado após conferência
   do crédito na conta da loja — nunca por captura de tela do cliente.
   Cartão é registrado após o resultado confirmado na Point.
6. Confere o código de retirada, o pagamento e, havendo álcool, o
   documento de quem efetivamente recebe. Registra a retirada uma única
   vez.
7. Cancelamento manual, com motivo obrigatório, é possível para pedido
   aceito, em preparação ou pronto (inclusive não retirado); os itens
   separados voltam à venda. Se já houve pagamento, a devolução é
   registrada como evento próprio até ser confirmada.

### 5.3 Estados

Pedido e pagamento são estados **separados**; nenhum sobrescreve o outro.
Na revisão v1.1, o estado `ACEITO` foi unificado a `EM_PREPARACAO` (aceitar o pedido já inicia a separação, mantendo o histórico completo de quem executou cada ação em `evento_pedido`).

```text
Pedido:        AGUARDANDO_ACEITE → EM_PREPARACAO
               → PRONTO_PARA_RETIRADA → RETIRADO
               AGUARDANDO_ACEITE → RECUSADO (com motivo)
               EM_PREPARACAO / PRONTO_PARA_RETIRADA
                 → CANCELADO (manual, com motivo)
               → EXPIRADO (prazo operacional, pós-piloto)

Pagamento:     AGUARDANDO_PAGAMENTO_PRESENCIAL → PAGO
               PAGO + cancelamento → DEVOLUCAO_PENDENTE → DEVOLVIDO

Disponibilidade no catálogo: DISPONIVEL | INDISPONIVEL (manual)
```

Transições inválidas são bloqueadas no back-end. Retirada só conclui com
pedido `PRONTO_PARA_RETIRADA` e pagamento `PAGO`, e uma segunda tentativa
com o mesmo código é impedida.

## 6. Requisitos funcionais

### Catálogo e preços

- **RF-01** Catálogo público conectado ao banco: nome, categoria,
  apresentação, preços por modalidade e disponibilidade, responsivo para
  celular e computador, com categorias e busca por nome (incluindo estado
  vazio). Busca e categorias respeitam as mesmas exclusões do catálogo.
- **RF-02** Tabaco fora do público, com bloqueio no back-end (não só
  ocultação visual) e proteção contra reativação acidental pela área
  administrativa. A seed já nasce sem cigarros.
- **RF-03** Produto é diferente de apresentação: um produto pode ser
  vendido como unidade, pacote e caixa, cada apresentação com código,
  rótulo, fator de conversão (ex.: caixa com 12) e preço próprios.
- **RF-04** Preço configurável por produto, apresentação e modalidade
  (dinheiro, Pix, débito, crédito), com exceção por item. Valores
  monetários em `DECIMAL`/`NUMERIC`, nunca `float`.
- **RF-05** Acréscimos de cartão calculados por **classe de cálculo com
  testes**, sem entidade de regras: a seed guarda só preços base, as
  regras vivem no código e o pedido guarda o acréscimo aplicado e sua
  justificativa. Regras atuais da loja a cobrir (detalhes pendentes na
  seção 15): itens de até R$ 2 geralmente sem acréscimo; contas a partir
  de R$ 50 com acréscimo de R$ 2; cachaças, vinhos, vodkas e Rum Montilla
  com acréscimo de R$ 1; doces, salgados e energéticos sem acréscimo
  quando comprados sozinhos; Água sem Gás, Citrus 1L e Isqueiro BIC com
  acréscimo de R$ 0,50.
- **RF-06** Preço e condições claros **antes** do envio: apresentação,
  quantidade, preço unitário da apresentação, subtotal, acréscimo em
  linha própria e total sempre visível na revisão. Trocar a modalidade
  recalcula e pede nova confirmação. Nada de revelar diferença só no
  último passo.
- **RF-07** Disponibilidade manual (disponível/indisponível), alterável
  por funcionário autorizado, com aviso ao cliente de que a loja
  confirma. Sem quantidade física, reserva ou promessa automática.
- **RF-08** Edição administrativa protegida de produtos, apresentações,
  preços e disponibilidade, com validação (sem preço negativo nem
  apresentação sem preço) e registro de quem alterou.

### Carrinho e pedido

- **RF-09** Carrinho com adicionar/remover/ajustar quantidade, linhas
  consolidadas e total estimado; preço e disponibilidade são
  reconsultados no envio — o navegador nunca é fonte de preço.
- **RF-10** Validação no back-end de quantidades (inteiras, positivas,
  limites por apresentação quando configurados), apresentações ativas e
  itens vendáveis naquela configuração.
- **RF-11** Identificação sem conta: nome e telefone, mínimos e para a
  finalidade informada. Telefone completo não aparece em página pública
  nem em tela sem necessidade operacional.
- **RF-12** Criação do pedido com total calculado no back-end a partir do
  banco e da modalidade escolhida, revalidando produto, apresentação,
  preço, disponibilidade e quantidade. O pedido guarda **snapshot** de
  nome, apresentação, quantidade, preço, subtotal, acréscimos, total,
  modalidade e horário: mudar o catálogo depois não altera pedido feito.
  Criação **idempotente**: clique repetido ou reenvio não duplica pedido.
- **RF-13** Condições e privacidade antes de concluir: enviar não é ser
  aceito, disponibilidade é confirmada manualmente, retirada é
  presencial, a loja pode ligar para o telefone informado. Aviso de
  privacidade simples com canal de contato. Marketing, se um dia existir,
  é consentimento separado, opcional e desmarcado — fora do MVP.
- **RF-14** Acompanhamento por link protegido com token aleatório (o
  número sequencial do pedido não é segredo): mostra só o estado
  necessário, motivo de recusa/cancelamento e código de retirada quando
  houver, sem expor dados de outros clientes nem permitir enumerar
  pedidos de terceiros.

### Painel e operação

- **RF-15** Login individual por funcionário, rotas internas protegidas
  no back-end, encerramento de sessão e recuperação segura de acesso.
  Nenhuma credencial administrativa no front-end.
- **RF-16** Painel de pedidos com polling de 5–10 segundos (sem tempo
  real/WebSocket sem problema medido), destaque para pedidos aguardando
  decisão e alerta sonoro com botão "ativar som" e opção de silenciar.
  A loja identifica pedido novo pelo painel, sem depender de WhatsApp.
- **RF-17** Aceite/recusa e estados conforme a seção 5.3, com conferência
  física antes do aceite, substituição só por ligação com concordância
  registrada (quem ligou, quando, o que o cliente aceitou) e cancelamento
  manual com motivo e responsável.
- **RF-18** Preparação com checklist de itens e quantidades, marcação de
  "pronto" e registro de quem realizou cada operação.
- **RF-19** Pagamento exclusivamente presencial (dinheiro, Pix presencial
  ou cartão na Point), registrado com modalidade, valor recebido, troco,
  funcionário, horário e referência do comprovante quando existir. Sem
  armazenar número completo de cartão, CVV ou credenciais financeiras.
  Troca de forma de pagamento no balcão exige recálculo e concordância
  antes de cobrar. Pedido pago e cancelado gera devolução pendente até a
  loja confirmar a devolução.
- **RF-20** Retirada com código aleatório não sequencial, validação de
  estado e pagamento, conferência de documento de quem recebe bebida
  alcoólica, bloqueio de retirada por menor de 18 anos, registro de
  funcionário, recebedor e data/hora — sem guardar cópia de documento
  sem necessidade comprovada — e impedimento de retirada duplicada.
- **RF-21** Registro mínimo de auditoria desde o MVP: quem fez o quê e
  quando nas operações internas (preço, disponibilidade, pedido,
  pagamento, cancelamento, retirada). Auditoria completa e relatórios são
  P2.

### Conformidade

- **RF-22** Aferição de idade para bebidas alcoólicas definida por
  **consulta jurídica antes de código** (issue #22), sem contar com
  dispensa: a dispensa pesquisada é do recebimento do sinal de idade para
  fornecedores de menor porte/menor risco, não autoriza vender álcool sem
  aferir. Autodeclaração ("tenho 18 anos") ou data de nascimento digitada
  não bastam como mecanismo. Guardar só resultado e referência técnica
  estritamente necessários; não coletar foto de documento, data de
  nascimento completa ou biometria sem necessidade comprovada. Em
  produção, sem aferição real aprovada, a compra de álcool fica
  bloqueada.
- **RF-23** Processo fiscal alinhado com o contador antes do piloto:
  mapear a emissão atual, confirmar obrigações para pedido pelo site com
  retirada na loja e definir se o sistema só registra a referência do
  documento emitido no processo atual. "Não emitir pelo sistema" não é
  dispensa de emissão.

## 7. Regras de negócio (resumo normativo)

1. Enviar pedido não significa que a loja aceitou.
2. Disponibilidade manual não garante quantidade física; a conferência
   humana antes do aceite é parte do fluxo, não exceção.
3. Falta de item exige recusa ou alteração com concordância do cliente,
   combinada por ligação e registrada. Sem contato, não se altera.
4. Total é calculado no back-end e congelado no snapshot do pedido.
5. Mudança de forma de pagamento exige recálculo e concordância antes da
   cobrança.
6. Pix presencial só é confirmado pelo crédito na conta da loja, nunca
   por captura de tela. Cartão, pelo resultado na Point.
7. Pedido não é retirado com pagamento pendente.
8. Quem recebe bebida alcoólica na loja tem a idade legal conferida em
   documento oficial.
9. Não há reserva digital nem baixa quantitativa automática no MVP.
10. Tabaco não é exposto publicamente em nenhuma superfície.
11. Sem aferição real de idade, álcool não é vendido em produção.
12. O processo fiscal continua obrigatório conforme o enquadramento da
    loja, mesmo que a emissão não seja feita por este sistema.

## 8. Requisitos não funcionais

- **Stack definida:** front React/Vite reaproveitando o projeto atual;
  back-end Java 21, Spring Boot 3, Spring Data JPA, Spring Security com
  JWT, PostgreSQL e Flyway. Regras de preço, pedido e permissão moram no
  servidor, nunca só no React.
- **Segurança:** HTTPS em produção; autorização no back-end testada
  (esconder botão não é controle de acesso); validação de entrada;
  limitação de tentativas e proteção contra abuso; segredos só em
  variável de ambiente; nenhum dado sensível em log; seed sem tabaco e
  sem dado real de cliente.
- **Privacidade:** dado pessoal mínimo, acesso restrito por função e
  finalidade informada. Telefone do cliente só onde a operação precisa.
- **Confiabilidade:** backup automático do banco com **restauração
  testada** em ambiente separado antes do lançamento; migrations aplicadas
  nunca são editadas, cria-se uma nova.
- **Qualidade:** testes automatizados nos fluxos que dão dinheiro —
  catálogo sem tabaco, cálculo de preço/acréscimo, criação idempotente
  com snapshot, aceite, pagamento, retirada, cancelamento com devolução,
  link de acompanhamento e bloqueio de álcool sem aferição real. Teste
  ponta a ponta em celular e computador, incluindo recusa,
  indisponibilidade e pagamento não confirmado. Bug corrigido ganha teste
  que reproduz o bug.
- **CI como gate:** GitHub Actions a cada PR, com o job chamado
  exatamente `build` (status check exigido pela proteção da `main`).
  Merge é do Guilherme, com CI verde.
- **Experiência:** mobile-first no catálogo; painel legível em ambiente
  de loja; preço por modalidade visível sem cálculo manual do cliente;
  estados do pedido em linguagem simples.
- **Deploy (decisão vigente):** front segue no GitHub Pages e o back-end
  roda local durante a Sprint 1. A escolha de hospedagem do back-end
  (Oracle gratuita, Railway ou VPS paga) só volta quando houver
  back-end/piloto para colocar no ar. Nada de criar infraestrutura antes
  da necessidade.

## 9. Modelo de dados conceitual (MVP — revisado v1.1)

Modelo consolidado em **9 tabelas** enxutas (eliminando tabelas 1:1 separadas para contato, acréscimo, token e retirada):

1. `categoria` — código, nome, subtítulo, ordem de exibição, ativa *(implementada na V1)*.
2. `produto` — categoria, nome, descrição, imagem, disponibilidade manual (`DISPONIVEL`/`INDISPONIVEL`), restrição regulamentar (`NENHUMA`/`ALCOOL`/`TABACO`), ativo *(implementada na V1)*.
3. `apresentacao` — produto, código, tipo (`UNIDADE`/`PACOTE`/`CAIXA`), rótulo, fator de conversão, ativa *(implementada na V1)*.
4. `preco` — apresentação, modalidade de pagamento (`DINHEIRO`/`PIX`/`DEBITO`/`CREDITO`), valor em `NUMERIC(10, 2)` *(implementada na V1)*.
5. `funcionario` — nome, login individual, hash de senha (BCrypt), papel (`ADMIN`/`ATENDENTE`), ativo.
6. `pedido` — código público, nome e telefone mínimos do cliente, modalidade escolhida, status do pedido, status do pagamento, subtotal, valor e justificativa de acréscimo aplicado, total, chave de idempotência, hash do token de acompanhamento, código aleatório de retirada, motivo de recusa/cancelamento e dados da retirada (`retirado_em`, `retirado_por_id`, `recebedor_nome`).
7. `item_pedido` — snapshot imutável de nome do produto, apresentação, fator de conversão, quantidade, preço unitário e subtotal.
8. `pagamento_pedido` — modalidade presencial, valor recebido, troco, status (`PAGO`/`DEVOLUCAO_PENDENTE`/`DEVOLVIDO`), referência do comprovante, funcionário e horário.
9. `evento_pedido` — auditoria mínima de quem fez o quê e quando nas transições de pedido e pagamento.

*(A tabela `verificacao_idade` só será criada se a consulta jurídica `#22` exigir formalmente esse registro.)*

**Não criar no MVP:** reserva de estoque, movimentação quantitativa de estoque, campanhas de marketing automatizadas e registros de pagamento online.

## 10. Integrações

- **Nenhuma integração externa é requisito do MVP.** O painel é o canal
  principal e a contingência.
- **Point Smart 2:** uso manual no MVP, com registro do resultado.
  Prova de conceito da API de Orders é P1 (backlog item 35) e a
  integração, se aprovada, é P2 (item 38). A existência do recurso não
  comprova que a conta e o aparelho da loja estejam habilitados.
- **WhatsApp:** fora do MVP. Antes de qualquer automação, validar a
  política vigente para álcool/tabaco e a diferença entre WhatsApp
  Business App e Business Platform (backlog item 37, P1). Não planejar
  Status ou listas do aplicativo Business para divulgar bebida alcoólica.
- **Pagamento online:** Mercado Pago ou equivalente só em P2, após
  validar elegibilidade da conta e produto de checkout (itens 39–42),
  com confirmação apenas por notificação validada e consulta ao provedor.
- **Fiscal:** processo atual da loja, alinhado com o contador (RF-23);
  integração fiscal não é premissa do MVP.

## 11. Princípios de experiência

- O cliente nunca faz conta de cabeça: preço por modalidade, acréscimo e
  total estão na tela antes do envio.
- "Pedido enviado" e "pedido aceito" são mensagens diferentes, em
  linguagem simples, com o próximo passo claro em cada estado.
- Erro e indisponibilidade têm saída: estado vazio na busca, motivo na
  recusa/cancelamento, telefone da loja visível quando algo travar.
- Painel pensado para operação real: pedido novo impossível de ignorar
  (destaque + som), ação destrutiva com confirmação e motivo, checklist
  de separação conferível item a item.
- Nenhuma tela pública expõe dado pessoal; nenhuma tela interna mostra
  dado sem necessidade operacional.

## 12. Critérios de lançamento do piloto

O piloto com clientes reais só abre quando **todos** estiverem cumpridos.
Eles não bloqueiam desenvolvimento nem teste interno, mas bloqueiam a
abertura:

1. **Idade:** consulta jurídica respondida e mecanismo de aferição real
   aprovado e demonstrável, substituindo a simulação; bloqueio de álcool
   sem aferição testado em produção.
2. **Fiscal:** procedimento escrito e validado pelo contador.
3. **Segurança e dados:** HTTPS, controle de acesso testado, dados
   minimizados, backup restaurado com sucesso em ambiente separado.
4. **Fluxo completo testado:** ponta a ponta em celular e computador,
   incluindo recusa, indisponibilidade, pagamento não confirmado,
   cancelamento com devolução e retirada duplicada bloqueada.
5. **Catálogo limpo:** nenhum produto de tabaco em catálogo, busca,
   categoria ou endpoint público; preços e acréscimos conferidos com a
   loja em exemplos de carrinho aprovados.
6. **Operação pronta:** funcionários com login individual, local físico
   de separação definido, painel com som testado no aparelho que será
   usado e procedimento manual de contingência conhecido pela equipe.

## 13. Roadmap

### Sprint 1 — Concluída (fundação)

Capacidade real: bloco de programação de 45 min/dia, seg–sex (3h45/semana). Entregas concluídas e fechadas:

1. `#1` (`#4`, `#5`, `#6`) Configurar CI — GitHub Actions com job `build`, PostgreSQL 16 e SonarQube Cloud.
2. `#2` (`#7`–`#10`) Modelar catálogo com Flyway (`V1` schema + `V2` seed `dev` sem tabaco).
3. `#3` (`#11`–`#14`) Endpoint público do catálogo (`GET /api/v1/catalogo`, `/categorias`, `/produtos/{id}`).

### Sprint 2 — Enxuta (P0: conformidade, decisões e infraestrutura)

Calibrada para `3h45/semana`:

1. `#42` Limpeza imediata em produção (remover tabaco, Google Analytics e código morto do front-end).
2. `#22` Decisões externas de bloqueio: consulta jurídica sobre álcool, processo fiscal (`RF-23`) e validação de 5–8 carrinhos reais de acréscimo de cartão pela loja (pré-requisito para destravar `#34`).
3. Consolidação de documentação (`PR #40`: `AGENTS.md`, `README.md` visual e revisão v1.1 deste PRD).
4. `#43` Deploy HTTPS do back-end com PostgreSQL, CORS e backup restaurável.

### Sprint 3 — Integração do catálogo e núcleo de pedidos (P0)

1. `#15` (`#31`, `#32`) Integração do front-end ao `GET /api/v1/catalogo` com testes reais.
2. `#17` (`#33`–`#36`) e `#44` (`RF-14`) Criação de pedido com snapshot, idempotência, cálculo no back-end (liberando `#34` somente após os 5–8 carrinhos validados) e acompanhamento público por link protegido com token.

### Pós-Sprint 3 — Operação do piloto (P1)

1. `#16` (`#37`–`#39`) Carrinho de compras e fluxo de envio no front-end.
2. `#18` Login individual por funcionário e auditoria mínima (`evento_pedido`).
3. `#19` + `#47` Painel responsivo de pedidos com polling 5–10s, alerta sonoro, transições simplificadas e checklist visual local.
4. `#45` + `#46` Gestão manual de disponibilidade e preços por apresentação/modalidade no painel.
5. `#20` + `#21` Registro de pagamento presencial (incluindo devolução em cancelamento) e conferência de retirada com código.

### Pós-piloto (P2 — somente após validação com clientes reais)

Expiração operacional de pedidos pendentes/não retirados, pausa manual de pedidos ("loja fechada agora"), divulgação com QR Code para o balcão, resumo semanal simples de métricas da operação e retirada por terceiro autorizado (se a loja pedir).

### Removidos do planejamento ativo (v1.1)

Os itens especulativos anteriormente listados como P2 no backlog inicial — integração com Point Smart 2, gateway de pagamentos online (Pix/cartão com webhooks e conciliação), automação de WhatsApp Business Platform, campanhas/marketing, CRM/funil/atribuição, kits/ofertas, estoque quantitativo com reserva digital, solicitação de cancelamento como entidade própria e multi-loja/SaaS — foram **retirados do planejamento ativo** para proteger o foco no piloto real. O histórico permanece preservado; qualquer reabertura exige demanda comprovada em operação real.

### Processo

- Sprint de 2 semanas; board no GitHub Projects; label de prioridade
  única (`p0`/`p1`/`p2`) além do tipo.
- Critérios de aceite curtos em Gherkin (3–5 por issue) e rastreabilidade
  issue → branch → PR → bug ligado à issue de origem.
- Issue parada há uma semana é quebrada em partes menores ou volta para o
  backlog. Se a sprint atrasar por estudo, trabalho ou doença,
  replaneja-se o escopo, não as horas.
- Definition of Done: código via PR, CI verde, testes passando, issue
  fechada com comentário do que foi feito.
- Nada é criado, fechado ou alterado no repositório sem o "pode" do
  Guilherme para aquela ação.

## 14. Riscos e mitigações

| Risco | Mitigação no produto |
| --- | --- |
| Cliente espera disponibilidade garantida e o item falta | Aviso explícito, conferência física antes do aceite, substituição só com concordância registrada |
| Total do site diverge do balcão | Preço por modalidade e acréscimo calculados no back-end, exemplos de carrinho aprovados pela loja, snapshot no pedido |
| Venda de álcool sem aferição adequada | Consulta jurídica primeiro, simulação proibida em produção, bloqueio sem aferição real, conferência de documento na retirada |
| Exposição de tabaco no canal online | Bloqueio no back-end, seed sem tabaco, teste automatizado de catálogo/busca |
| Pedido duplicado por clique/reenvio | Criação idempotente |
| Pagamento registrado errado ou por captura de tela | Registro manual com responsável, Pix confirmado no crédito, cartão pelo resultado da Point, retirada só com `PAGO` |
| Vazamento de dado pessoal | Dado mínimo, link de acompanhamento com token, telefone fora de telas públicas, acesso por login individual |
| Escopo crescer além da capacidade (3h45/semana) | Primeiro corte menor, P1/P2 fora do piloto, regra "a loja real manda", issue parada é quebrada ou volta ao backlog |
| Dependência de integração não validada | MVP sem integração externa; Point, WhatsApp e pagamento online só após prova de conceito e validação de política/elegibilidade |

## 15. Perguntas abertas e decisões pendentes

Registrar a resposta na issue correspondente e atualizar este PRD quando
decidir. Enquanto não houver decisão, não inventar requisito:

1. **Acréscimos de cartão (issue `#34` pausada até validação):** antes de implementar qualquer cálculo de acréscimo, validar **5–8 carrinhos reais** com a loja (produtos/apresentações, quantidades, modalidade, preço individual, acréscimos aplicáveis, total final e confirmação da loja), respeitando a fronteira:
   - Preço por produto/apresentação/modalidade (e acréscimo específico de item, quando confirmado) → tabela `preco`.
   - Acréscimo sobre o pedido inteiro → motor de pedidos, **somente se confirmado**.
   - **Proibido:** cobrar duas vezes o mesmo acréscimo ou espalhar regras por substring de nome de produto no Java.
2. **Idade:** qual mecanismo a consulta jurídica aprova para o porte e o
   modelo da loja, com qual provedor e custo, e o que exatamente fica
   guardado como evidência?
3. **Fiscal:** qual documento a loja emite hoje e o que muda para pedido
   pelo site com retirada presencial, segundo o contador?
4. **Operação:** horário de funcionamento e pausa de pedidos ("loja
   fechada agora") entram no piloto ou a loja controla manualmente?
   Qual o prazo para pedido aguardando aceite expirar (P1) e para pedido
   pronto não retirado ser cancelado?
5. **Pagamento no balcão:** troco para dinheiro é informado no pedido ou
   resolvido na retirada? Como registrar pagamento dividido em mais de
   uma forma, se a loja aceitar?
6. **Cancelamento pelo cliente:** no MVP, ele liga para a loja e o
   funcionário cancela com motivo; a solicitação formal pelo link é P1.
   Confirmar se esse caminho basta no piloto.
7. **Deploy do piloto:** onde o back-end roda quando sair do local
   (Oracle gratuita, Railway ou VPS paga), com qual domínio e custo
   mensal aceitável para a loja?
8. **Preço Pix × dinheiro:** a regra concreta de diferenciação deve ser
   conferida com contador/assessoria antes de configurar os preços; não
   codificar regra universal sem validar a política comercial e jurídica
   da loja.

## 16. Referências regulatórias e técnicas

Resumo do que fundamentou o backlog v2.1; este PRD não é parecer jurídico
nem fiscal, e o enquadramento da loja precisa de validação profissional
antes do lançamento:

- **Tabaco:** a RDC Anvisa nº 840/2023 proíbe a comercialização de
  produtos fumígenos derivados do tabaco pela internet — daí a exclusão
  total do catálogo online, inclusive preços e busca.
- **Idade e álcool:** a Lei nº 15.211/2025 (ECA Digital) e o guia da ANPD
  de aferição de idade tratam a comercialização digital de bebidas
  alcoólicas como alto risco e consideram autodeclaração insuficiente,
  com proporcionalidade e dispensas específicas para alguns fornecedores
  de menor porte. Validar o enquadramento da loja antes de liberar
  compras.
- **Preço por modalidade:** a Lei nº 13.455/2017 permite diferenciação de
  preços por instrumento de pagamento com informação visível ao
  consumidor. A MP nº 1.288/2025 perdeu eficácia em 02/06/2025 e não deve
  ser usada como fundamento vigente.
- **WhatsApp:** a política do WhatsApp Business distingue o aplicativo
  Business (mensagens sobre verticais reguladas proibidas) da Business
  Platform (álcool admitido no Brasil sob condições, idade mínima de 18
  anos e sem experiência de comércio dentro do WhatsApp), com opt-in e
  opt-out. Por isso o MVP não depende de WhatsApp.
- **Point:** o Mercado Pago anunciou a integração da Point com a API de
  Orders, incluindo a Point Smart 2; a habilitação da conta e do aparelho
  da loja ainda precisa ser provada em prova de conceito.

Fontes completas estão na seção 9 do backlog v2.1 que originou este PRD.

## 17. Glossário

- **Apresentação:** forma vendável de um produto (unidade, pacote, caixa),
  com código, quantidade e preço próprios.
- **Snapshot:** cópia congelada dos dados do item/pedido no momento da
  criação, imune a mudanças posteriores de catálogo.
- **Disponibilidade manual:** indicação disponível/indisponível mantida
  pela loja, sem quantidade física por trás.
- **Primeiro corte:** menor fluxo ponta a ponta para teste interno
  (seção 4.1).
- **Piloto:** primeira operação com clientes reais, após os critérios da
  seção 12.
- **P0/P1/P2:** necessário para o piloto / pós-piloto antes de ampliar /
  evolução após validação.

## Histórico de versões

| Versão | Data | Mudança |
| --- | --- | --- |
| 1.0 | 26/12/2026 | Primeira versão, consolidando especificação de 25/12/2026, backlog v2.1 e decisões v2.2 |
| 1.1 | 31/12/2026 | Consolidação pós-Auditoria Adversarial 10X: modelo enxuto em 9 tabelas, unificação `ACEITO` → `EM_PREPARACAO`, pausa de `#34` até 5–8 carrinhos validados, Sprint 2/3 calibradas para 3h45/semana e corte do P2 especulativo |
