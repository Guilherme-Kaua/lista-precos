package com.listaprecos.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.listaprecos.catalogo.model.Apresentacao;
import com.listaprecos.catalogo.model.Categoria;
import com.listaprecos.catalogo.model.DisponibilidadeProduto;
import com.listaprecos.catalogo.model.ModalidadePagamento;
import com.listaprecos.catalogo.model.Produto;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import com.listaprecos.catalogo.model.TipoApresentacao;
import com.listaprecos.catalogo.repository.ApresentacaoRepository;
import com.listaprecos.catalogo.repository.CategoriaRepository;
import com.listaprecos.catalogo.repository.PrecoRepository;
import com.listaprecos.catalogo.repository.ProdutoRepository;
import com.listaprecos.catalogo.service.CatalogoPublicoService;
import java.math.BigDecimal;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.flyway.default-schema=catalogo_publico_api_test",
        "spring.flyway.schemas=catalogo_publico_api_test",
        "spring.flyway.create-schemas=true",
        "spring.jpa.properties.hibernate.default_schema=catalogo_publico_api_test"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CatalogoPublicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ApresentacaoRepository apresentacaoRepository;

    @Autowired
    private PrecoRepository precoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limparBancoIsolado() {
        precoRepository.deleteAllInBatch();
        apresentacaoRepository.deleteAllInBatch();
        produtoRepository.deleteAllInBatch();
        categoriaRepository.deleteAllInBatch();
    }

    @Test
    void deveRetornarCatalogoPublicoSemAutenticacaoComApresentacoesEPrecosPorModalidade() throws Exception {
        Categoria cervejas = categoriaRepository.save(
                new Categoria("cervejas-lata", "Cervejas Lata", "Latas 350ml", 1));

        Produto heineken = new Produto(
                cervejas,
                "Heineken 350ml",
                "Cerveja pilsen lata 350ml",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.ALCOOL);

        Apresentacao caixa = heineken.adicionarApresentacao(
                "HEINEKEN-CX12", TipoApresentacao.CAIXA, "Caixa com 12 latas", 12);
        caixa.definirPreco(ModalidadePagamento.CREDITO, new BigDecimal("64.00"));
        caixa.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("62.00"));
        caixa.definirPreco(ModalidadePagamento.DEBITO, new BigDecimal("64.00"));
        caixa.definirPreco(ModalidadePagamento.PIX, new BigDecimal("62.00"));

        Apresentacao unidade = heineken.adicionarApresentacao(
                "HEINEKEN-UN", TipoApresentacao.UNIDADE, "Unidade 350ml", 1);
        unidade.definirPreco(ModalidadePagamento.CREDITO, new BigDecimal("6.50"));
        unidade.definirPreco(ModalidadePagamento.DEBITO, new BigDecimal("6.50"));
        unidade.definirPreco(ModalidadePagamento.PIX, new BigDecimal("6.00"));
        unidade.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("6.00"));

        Apresentacao desativada = heineken.adicionarApresentacao(
                "HEINEKEN-PK6-INATIVA", TipoApresentacao.PACOTE, "Pack 6 inativo", 6);
        desativada.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("35.00"));

        Produto salvo = produtoRepository.saveAndFlush(heineken);
        Long idApresentacaoInativa = apresentacaoRepository.findByCodigo("HEINEKEN-PK6-INATIVA")
                .orElseThrow()
                .getId();
        jdbcTemplate.update(
                "UPDATE catalogo_publico_api_test.apresentacao SET ativa = FALSE WHERE id = ?",
                idApresentacaoInativa);

        MvcResult result = mockMvc.perform(get("/api/v1/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avisoDisponibilidade").value(CatalogoPublicoService.AVISO_DISPONIBILIDADE))
                .andExpect(jsonPath("$.totalProdutos").value(1))
                .andExpect(jsonPath("$.categorias", hasSize(1)))
                .andExpect(jsonPath("$.categorias[0].codigo").value("cervejas-lata"))
                .andExpect(jsonPath("$.produtos", hasSize(1)))
                .andExpect(jsonPath("$.produtos[0].id").value(salvo.getId()))
                .andExpect(jsonPath("$.produtos[0].nome").value("Heineken 350ml"))
                .andExpect(jsonPath("$.produtos[0].categoria.codigo").value("cervejas-lata"))
                .andExpect(jsonPath("$.produtos[0].disponibilidade").value("DISPONIVEL"))
                .andExpect(jsonPath("$.produtos[0].podeSerPedido").value(true))
                .andExpect(jsonPath("$.produtos[0].apresentacoes", hasSize(2)))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].codigo").value("HEINEKEN-UN"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].tipo").value("UNIDADE"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].fatorConversao").value(1))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[0].modalidade").value("DINHEIRO"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[0].valor").value(6.00))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[1].modalidade").value("PIX"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[1].valor").value(6.00))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[2].modalidade").value("DEBITO"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[2].valor").value(6.50))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[3].modalidade").value("CREDITO"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[0].precos[3].valor").value(6.50))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[1].codigo").value("HEINEKEN-CX12"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[1].tipo").value("CAIXA"))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[1].fatorConversao").value(12))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[1].precos[0].valor").value(62.00))
                .andExpect(jsonPath("$.produtos[0].apresentacoes[1].precos[3].valor").value(64.00))
                .andReturn();

        String json = result.getResponse().getContentAsString().toLowerCase(Locale.ROOT);
        assertThat(json)
                .doesNotContain("estoque")
                .doesNotContain("quantidade")
                .doesNotContain("reserva")
                .doesNotContain("heineken-pk6-inativa");
    }

    @Test
    void deveSinalizarProdutoIndisponivelComoNaoPedivelSemPromessaDeEstoque() throws Exception {
        Categoria aguas = categoriaRepository.save(new Categoria("aguas", "Águas", null, 1));
        Categoria energeticos = categoriaRepository.save(new Categoria("energeticos", "Energéticos", null, 2));

        criarProdutoComPreco(
                aguas,
                "Água sem Gás 500ml",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "AGUA-500-UN",
                new BigDecimal("2.00"));
        criarProdutoComPreco(
                energeticos,
                "Red Bull 250ml",
                DisponibilidadeProduto.INDISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "REDBULL-250-UN",
                new BigDecimal("10.00"));

        mockMvc.perform(get("/api/v1/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias", hasSize(2)))
                .andExpect(jsonPath("$.totalProdutos").value(2))
                .andExpect(jsonPath("$.produtos[0].nome").value("Água sem Gás 500ml"))
                .andExpect(jsonPath("$.produtos[0].disponibilidade").value("DISPONIVEL"))
                .andExpect(jsonPath("$.produtos[0].podeSerPedido").value(true))
                .andExpect(jsonPath("$.produtos[1].nome").value("Red Bull 250ml"))
                .andExpect(jsonPath("$.produtos[1].disponibilidade").value("INDISPONIVEL"))
                .andExpect(jsonPath("$.produtos[1].podeSerPedido").value(false));
    }

    @Test
    void deveBloquearTabacoEItensInativosEmTodasAsRespostasPublicas() throws Exception {
        Categoria bebidas = categoriaRepository.save(new Categoria("bebidas", "Bebidas", null, 1));
        Categoria cigarros = categoriaRepository.save(new Categoria("cigarros", "Cigarros", null, 2));
        Categoria categoriaInativa = categoriaRepository.save(new Categoria("oculta", "Oculta", null, 3));

        Produto coca = criarProdutoComPreco(
                bebidas,
                "Coca-Cola 2L",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "COCA-2L-UN",
                new BigDecimal("12.00"));
        Produto tabacoMisto = criarProdutoComPreco(
                bebidas,
                "Cigarro Avulso",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.TABACO,
                "TABACO-MISTO-UN",
                new BigDecimal("1.00"));
        Produto rothmans = criarProdutoComPreco(
                cigarros,
                "Rothmans Azul",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.TABACO,
                "ROTHMANS-CX",
                new BigDecimal("11.00"));
        Produto produtoInativo = criarProdutoComPreco(
                bebidas,
                "Suco Inativo",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "SUCO-INATIVO-UN",
                new BigDecimal("7.00"));
        criarProdutoComPreco(
                categoriaInativa,
                "Produto Categoria Inativa",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "CAT-INATIVA-UN",
                new BigDecimal("5.00"));

        jdbcTemplate.update(
                "UPDATE catalogo_publico_api_test.produto SET ativo = FALSE WHERE id = ?",
                produtoInativo.getId());
        jdbcTemplate.update(
                "UPDATE catalogo_publico_api_test.categoria SET ativa = FALSE WHERE id = ?",
                categoriaInativa.getId());

        mockMvc.perform(get("/api/v1/catalogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias", hasSize(1)))
                .andExpect(jsonPath("$.categorias[0].codigo").value("bebidas"))
                .andExpect(jsonPath("$.totalProdutos").value(1))
                .andExpect(jsonPath("$.produtos[0].nome").value("Coca-Cola 2L"));

        mockMvc.perform(get("/api/v1/catalogo/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigo").value("bebidas"));

        mockMvc.perform(get("/api/v1/catalogo").param("busca", "Rothmans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(0))
                .andExpect(jsonPath("$.produtos", hasSize(0)));

        mockMvc.perform(get("/api/v1/catalogo").param("busca", "cigarro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(0))
                .andExpect(jsonPath("$.produtos", hasSize(0)));

        mockMvc.perform(get("/api/v1/catalogo").param("categoria", "cigarros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(0))
                .andExpect(jsonPath("$.produtos", hasSize(0)));

        mockMvc.perform(get("/api/v1/catalogo/produtos/{id}", rothmans.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/catalogo/produtos/{id}", tabacoMisto.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/catalogo/produtos/{id}", produtoInativo.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/catalogo/produtos/{id}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/catalogo/produtos/{id}", coca.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(coca.getId()))
                .andExpect(jsonPath("$.nome").value("Coca-Cola 2L"))
                .andExpect(jsonPath("$.disponibilidade").value("DISPONIVEL"))
                .andExpect(jsonPath("$.podeSerPedido").value(true))
                .andExpect(jsonPath("$.apresentacoes", hasSize(1)));
    }

    @Test
    void deveFiltrarPorCategoriaEBuscarPorNomeComCasosDeBorda() throws Exception {
        Categoria cervejas = categoriaRepository.save(new Categoria("cervejas-lata", "Cervejas Lata", null, 1));
        Categoria sucos = categoriaRepository.save(new Categoria("sucos", "Sucos", null, 2));

        criarProdutoComPreco(
                cervejas,
                "Heineken 350ml",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.ALCOOL,
                "HEIN-350-UN",
                new BigDecimal("6.00"));
        criarProdutoComPreco(
                cervejas,
                "Brahma Chopp 350ml",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.ALCOOL,
                "BRAH-350-UN",
                new BigDecimal("4.00"));
        criarProdutoComPreco(
                sucos,
                "Citrus 1L",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA,
                "CITR-1L-UN",
                new BigDecimal("8.00"));

        mockMvc.perform(get("/api/v1/catalogo").param("categoria", "CERVEJAS-LATA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias", hasSize(2)))
                .andExpect(jsonPath("$.totalProdutos").value(2))
                .andExpect(jsonPath("$.produtos[0].nome").value("Brahma Chopp 350ml"))
                .andExpect(jsonPath("$.produtos[1].nome").value("Heineken 350ml"));

        mockMvc.perform(get("/api/v1/catalogo").param("busca", "heineken"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(1))
                .andExpect(jsonPath("$.produtos[0].nome").value("Heineken 350ml"));

        mockMvc.perform(get("/api/v1/catalogo")
                        .param("categoria", "cervejas-lata")
                        .param("busca", "brahma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(1))
                .andExpect(jsonPath("$.produtos[0].nome").value("Brahma Chopp 350ml"));

        mockMvc.perform(get("/api/v1/catalogo")
                        .param("categoria", "   ")
                        .param("busca", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(3));

        mockMvc.perform(get("/api/v1/catalogo").param("busca", "100%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(0));

        mockMvc.perform(get("/api/v1/catalogo").param("busca", "_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProdutos").value(0));
    }

    private Produto criarProdutoComPreco(
            Categoria categoria,
            String nome,
            DisponibilidadeProduto disponibilidade,
            RestricaoRegulamentar restricao,
            String codigoApresentacao,
            BigDecimal valorBase) {
        Produto produto = new Produto(categoria, nome, null, disponibilidade, restricao);
        Apresentacao apresentacao = produto.adicionarApresentacao(
                codigoApresentacao, TipoApresentacao.UNIDADE, "Unidade", 1);
        apresentacao.definirPreco(ModalidadePagamento.DINHEIRO, valorBase);
        apresentacao.definirPreco(ModalidadePagamento.PIX, valorBase);
        apresentacao.definirPreco(ModalidadePagamento.DEBITO, valorBase.add(new BigDecimal("0.50")));
        apresentacao.definirPreco(ModalidadePagamento.CREDITO, valorBase.add(new BigDecimal("0.50")));
        return produtoRepository.saveAndFlush(produto);
    }
}
