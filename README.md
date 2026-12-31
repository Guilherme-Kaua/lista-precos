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

- **Front-end (`lista-precos/`):** React 19, Vite, JavaScript, HTML, CSS, ESLint e `node --test`
- **Back-end (`backend/`):** Java 21, Spring Boot 3.5, Spring Data JPA, PostgreSQL, Flyway e JaCoCo
- **Qualidade/CI:** GitHub Actions (`build`) e SonarQube Cloud

## Como rodar

### Front-end

Requer Node.js instalado. O código fica na pasta `lista-precos` dentro do repositório:

```bash
cd lista-precos
npm install
npm run dev
```

Para validar e gerar a versão de produção:

```bash
npm run lint
npm test
npm run build
```

### Back-end

Requer Java 21 e PostgreSQL configurados via variáveis de ambiente (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, com perfil `dev` opcional para carregar o seed de desenvolvimento sem tabaco):

```bash
cd backend
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
