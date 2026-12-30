package com.listaprecos.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import com.listaprecos.catalogo.model.Apresentacao;
import com.listaprecos.catalogo.model.Categoria;
import com.listaprecos.catalogo.model.DisponibilidadeProduto;
import com.listaprecos.catalogo.model.ModalidadePagamento;
import com.listaprecos.catalogo.model.Preco;
import com.listaprecos.catalogo.model.Produto;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import com.listaprecos.catalogo.model.TipoApresentacao;
import com.listaprecos.catalogo.repository.ApresentacaoRepository;
import com.listaprecos.catalogo.repository.CategoriaRepository;
import com.listaprecos.catalogo.repository.PrecoRepository;
import com.listaprecos.catalogo.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles({"test", "dev"})
@TestPropertySource(properties = {
        "spring.flyway.default-schema=dev_seed_test",
        "spring.flyway.schemas=dev_seed_test",
        "spring.flyway.create-schemas=true",
        "spring.jpa.properties.hibernate.default_schema=dev_seed_test"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CatalogoDevSeedTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ApresentacaoRepository apresentacaoRepository;

    @Autowired
    private PrecoRepository precoRepository;

    @Test
    void devePopularCatalogoDeDesenvolvimentoSemTabacoEComDisponibilidadeManual() {
        List<Categoria> categorias = categoriaRepository.findByAtivaTrueOrderByOrdemExibicaoAscNomeAsc();
        List<Produto> produtos = produtoRepository.findAll();

        assertThat(categorias).hasSizeGreaterThanOrEqualTo(6);
        assertThat(produtos).hasSizeGreaterThanOrEqualTo(7);

        // Regra inegociável: seed sem tabaco
        assertThat(produtoRepository.existsByRestricaoRegulamentar(RestricaoRegulamentar.TABACO)).isFalse();
        assertThat(categorias)
                .extracting(c -> c.getNome().toLowerCase(Locale.ROOT))
                .noneMatch(nome -> nome.contains("cigarro") || nome.contains("tabaco"));
        assertThat(produtos)
                .extracting(p -> p.getNome().toLowerCase(Locale.ROOT))
                .noneMatch(nome -> nome.contains("cigarro") || nome.contains("tabaco"));

        // Itens disponíveis e indisponíveis (disponibilidade manual)
        assertThat(produtoRepository.findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto.DISPONIVEL))
                .isNotEmpty();
        assertThat(produtoRepository.findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto.INDISPONIVEL))
                .isNotEmpty();
    }

    @Test
    void devePopularApresentacoesComFatorDeConversaoEPrecosPorModalidade() {
        Apresentacao heinekenUn = apresentacaoRepository.findByCodigo("HEINEKEN-350-UN").orElseThrow();
        Apresentacao heinekenCx = apresentacaoRepository.findByCodigo("HEINEKEN-350-CX12").orElseThrow();
        Apresentacao coronaPk = apresentacaoRepository.findByCodigo("CORONA-330-PK6").orElseThrow();

        assertThat(heinekenUn.getTipo()).isEqualTo(TipoApresentacao.UNIDADE);
        assertThat(heinekenUn.getFatorConversao()).isEqualTo(1);
        assertThat(heinekenCx.getTipo()).isEqualTo(TipoApresentacao.CAIXA);
        assertThat(heinekenCx.getFatorConversao()).isEqualTo(12);
        assertThat(coronaPk.getTipo()).isEqualTo(TipoApresentacao.PACOTE);
        assertThat(coronaPk.getFatorConversao()).isEqualTo(6);

        List<Preco> precosCaixa = precoRepository
                .findByApresentacaoIdOrderByModalidadePagamentoAsc(heinekenCx.getId());
        assertThat(precosCaixa).hasSize(ModalidadePagamento.values().length);

        BigDecimal valorDinheiro = precoRepository
                .findByApresentacaoIdAndModalidadePagamento(heinekenCx.getId(), ModalidadePagamento.DINHEIRO)
                .orElseThrow()
                .getValor();
        BigDecimal valorCredito = precoRepository
                .findByApresentacaoIdAndModalidadePagamento(heinekenCx.getId(), ModalidadePagamento.CREDITO)
                .orElseThrow()
                .getValor();

        assertThat(valorDinheiro).isEqualByComparingTo("62.00");
        assertThat(valorCredito).isEqualByComparingTo("64.00");
    }
}
