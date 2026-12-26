# lista-precos

Página em React com a lista de preços de uma loja, organizada por categorias. Fiz para consultar preço rápido no celular, sem abrir planilha.

O projeto está evoluindo para um sistema de pedidos com retirada presencial. O documento de produto é o [PRD](docs/PRD.md): visão, escopo do MVP, regras de negócio e critérios de lançamento do piloto.

## Screenshots

![Lista de preços em tela de desktop, com categorias e preços por unidade, caixa e cartão](docs/screenshots/lista-precos-desktop.jpg)

*Versão desktop da lista de preços, organizada por categorias.*

<p>
  <img src="docs/screenshots/lista-precos-mobile.jpg" alt="Lista de preços no celular" width="320">
  <img src="docs/screenshots/lista-precos-mobile-busca.jpg" alt="Busca por produto na lista de preços no celular" width="320">
</p>

*Uso no celular, incluindo a busca por produto.*

## O que a página faz

- Produtos separados por categoria (bebidas, doces, salgadinhos e outras)
- Busca por nome do produto dentro da categoria
- Ordenação dos itens
- Preço da unidade, da caixa e no cartão, quando existem
- Layout pensado para celular

## Tecnologias

- React
- Vite
- JavaScript, HTML e CSS
- ESLint

## Como rodar

Requer Node.js instalado. O código fica na pasta `lista-precos` dentro do repositório:

```bash
cd lista-precos
npm install
npm run dev
```

Para gerar a versão de produção:

```bash
npm run build
```
