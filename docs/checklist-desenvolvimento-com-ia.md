# Checklist de desenvolvimento com IA — lista-precos

Fluxo enxuto para uma pessoa só desenvolvendo com agente de IA, sem transformar
o projeto em cerimônia. Use em toda issue; pule item só dizendo por quê na PR.

## 1. Antes de pedir código

- [ ] A issue diz o problema, o fluxo e o critério de aceite em linguagem da loja?
- [ ] Está claro o que está **fora** do escopo desta issue?
- [ ] A tarefa cabe numa sessão curta? Se não, quebrei em sub-issues?
- [ ] Li o `AGENTS.md` e o código vizinho antes de gerar qualquer coisa?
- [ ] Falta alguma decisão da loja, preço, regra fiscal ou jurídica? Se sim,
      parei e perguntei em vez de deixar a IA inventar.

## 2. Pedindo para a IA

- [ ] Pedi primeiro um plano curto (arquivos que mudam, testes que provam)
      antes do código, em mudança que mexe em schema, contrato ou regra?
- [ ] O pedido cita a issue, as regras do `AGENTS.md` que importam e o que
      **não** fazer?
- [ ] Um objetivo por sessão, contexto limpo. Assunto novo, sessão nova.
- [ ] Modelo forte para planejar/refatorar/depurar o difícil; modelo rápido
      para boilerplate e tarefa mecânica. Uma assinatura basta para começar.

## 3. Revisando o que a IA gerou

- [ ] Li o diff inteiro e sei explicar cada mudança?
- [ ] A IA inventou API, campo, preço, regra ou dependência que não existe?
- [ ] Mudou arquivo que não devia, refatorou de quebra ou trocou padrão do
      projeto sem necessidade?
- [ ] Autorização está no back-end e testada, não só escondida no front?
- [ ] Nenhum segredo, senha, chave Pix real ou dado de cliente no diff?
- [ ] Tabaco continua fora do catálogo/busca pública? Álcool continua
      bloqueado sem aferição real?
- [ ] Preço/total continua vindo do back-end, com snapshot no pedido?
- [ ] Migration nova em vez de editar migration aplicada? Seed sem tabaco e
      sem dado real?

## 4. Testando (validação barata vence prompt longo)

- [ ] Front: `npm run lint` e `npm run build` em `lista-precos/` passaram?
- [ ] Back-end (quando existir): testes do módulo e build completo passaram?
- [ ] Fluxo que dá dinheiro tem teste: catálogo sem tabaco, preço por
      modalidade, acréscimo de cartão, pedido com snapshot e idempotência,
      pagamento presencial, retirada só com pedido pago?
- [ ] Testei o caminho triste: quantidade inválida, apresentação desativada,
      produto indisponível, clique repetido, funcionário sem permissão?
- [ ] Rodei o fluxo na mão no celular (catálogo/painel), incluindo estado
      vazio, erro e carregando?

## 5. Segunda opinião e PR

- [ ] Outro modelo/ferramenta revisou o PR (ou CodeRabbit/Copilot review,
      se estiver ativo)? Review de IA é primeira passada, não aprovação.
- [ ] CI verde, com o job chamado exatamente `build`?
- [ ] PR pequena, dizendo o que mudou, por quê, como testei e o que ficou
      de fora, com link para a issue?
- [ ] Atualizei spec/`AGENTS.md`/decisão se a mudança alterou regra do projeto?

## 6. Depois do merge

- [ ] Conferi o comportamento no ambiente real (preview/produção), não só no
      meu computador?
- [ ] Erro em produção aparece em algum lugar que eu vejo (log/Sentry), com
      contexto suficiente para depurar, sem dado pessoal desnecessário?
- [ ] Backup do banco existe e já foi restaurado de verdade pelo menos uma vez?
- [ ] Issue parada há uma semana: quebrei em partes menores ou voltei para o
      backlog, em vez de deixar apodrecendo no board?

## Ferramentas (o que vale copiar do pessoal que só usa IA)

| Uso | Escolha aqui | Quando trocar |
|---|---|---|
| Agente de código | Uma assinatura: Claude Code ou Copilot no editor | Só pague a segunda quando a primeira virar gargalo medido |
| Code review | Outro modelo revisando o PR; CodeRabbit/Copilot se já estiver pago | Se o ruído passar do ganho, volte ao checklist manual |
| Banco | PostgreSQL com Flyway; gerenciado (Neon/Supabase só como Postgres) ou no host com backup externo | BaaS com regra no front e RLS como única defesa: não |
| Auth | Login por funcionário no back-end, papel e auditoria mínima | Login social/auth terceirizada só se a loja pedir de verdade |
| Deploy | Front estático simples; API em host pago pequeno ou VPS com Docker | Free que dorme/pausa/expira não serve para a loja em produção |
| Erro/analytics | Log estruturado + Sentry quando houver produção | Analytics de produto só quando houver pergunta concreta |
| Pagamento | Presencial registrado, sem gateway | Pix antecipado só com decisão nova da loja e webhook idempotente |

Regra de bolso: **não aceite diff que você não sabe explicar, e não pague
ferramenta para resolver problema que você ainda não mediu.**
