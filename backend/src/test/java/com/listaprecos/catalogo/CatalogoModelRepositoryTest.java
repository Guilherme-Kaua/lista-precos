package com.listaprecos.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class CatalogoModelRepositoryTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ApresentacaoRepository apresentacaoRepository;

    @Autowired
    private PrecoRepository precoRepository;

    @Test
    void deveManterApresentacoesIndependentesComRotuloFatorEPrecoProprios() {
        Categoria cervejas = categoriaRepository.save(
                new Categoria("cervejas-lata-teste", "Cervejas Lata", "350ml", 1));

        Produto heineken = new Produto(
                cervejas,
                "Heineken 350ml",
                "Lata 350ml",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.ALCOOL);

        Apresentacao unidade = heineken.adicionarApresentacao(
                "HEINEKEN-TEST-UN", TipoApresentacao.UNIDADE, "Unidade 350ml", 1);
        unidade.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("6.00"));
        unidade.definirPreco(ModalidadePagamento.CREDITO, new BigDecimal("6.50"));

        Apresentacao caixa = heineken.adicionarApresentacao(
                "HEINEKEN-TEST-CX12", TipoApresentacao.CAIXA, "Caixa com 12 latas", 12);
        caixa.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("62.00"));
        caixa.definirPreco(ModalidadePagamento.CREDITO, new BigDecimal("64.00"));

        Produto salvo = produtoRepository.saveAndFlush(heineken);

        List<Apresentacao> apresentacoes = apresentacaoRepository
                .findByProdutoIdOrderByFatorConversaoAscIdAsc(salvo.getId());

        assertThat(apresentacoes).hasSize(2);
        assertThat(apresentacoes.get(0).getTipo()).isEqualTo(TipoApresentacao.UNIDADE);
        assertThat(apresentacoes.get(0).getRotulo()).isEqualTo("Unidade 350ml");
        assertThat(apresentacoes.get(0).getFatorConversao()).isEqualTo(1);
        assertThat(apresentacoes.get(0).obterValorPara(ModalidadePagamento.DINHEIRO))
                .contains(new BigDecimal("6.00"));

        assertThat(apresentacoes.get(1).getTipo()).isEqualTo(TipoApresentacao.CAIXA);
        assertThat(apresentacoes.get(1).getRotulo()).isEqualTo("Caixa com 12 latas");
        assertThat(apresentacoes.get(1).getFatorConversao()).isEqualTo(12);
        assertThat(apresentacoes.get(1).obterValorPara(ModalidadePagamento.DINHEIRO))
                .contains(new BigDecimal("62.00"));
        assertThat(apresentacoes.get(1).obterValorPara(ModalidadePagamento.CREDITO))
                .contains(new BigDecimal("64.00"));
    }

    @Test
    void deveConsultarPrecoPorModalidadeComBigDecimalSemFloatEImpedirDuplicidade() {
        Categoria sucos = categoriaRepository.save(
                new Categoria("sucos-teste", "Sucos", null, 2));

        Produto citrus = new Produto(
                sucos,
                "Citrus 1L",
                "Garrafa 1L",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA);

        Apresentacao garrafa = citrus.adicionarApresentacao(
                "CITRUS-TEST-1L", TipoApresentacao.UNIDADE, "Garrafa 1L", 1);
        garrafa.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("8.00"));
        garrafa.definirPreco(ModalidadePagamento.PIX, new BigDecimal("8.00"));
        garrafa.definirPreco(ModalidadePagamento.DEBITO, new BigDecimal("8.50"));
        garrafa.definirPreco(ModalidadePagamento.CREDITO, new BigDecimal("8.50"));

        produtoRepository.saveAndFlush(citrus);
        Apresentacao persistida = apresentacaoRepository.findByCodigo("CITRUS-TEST-1L").orElseThrow();

        Preco dinheiro = precoRepository
                .findByApresentacaoIdAndModalidadePagamento(persistida.getId(), ModalidadePagamento.DINHEIRO)
                .orElseThrow();
        Preco credito = precoRepository
                .findByApresentacaoIdAndModalidadePagamento(persistida.getId(), ModalidadePagamento.CREDITO)
                .orElseThrow();

        assertThat(dinheiro.getValor()).isEqualByComparingTo("8.00");
        assertThat(dinheiro.getValor().scale()).isEqualTo(2);
        assertThat(credito.getValor()).isEqualByComparingTo("8.50");
        assertThat(credito.getValor().subtract(dinheiro.getValor())).isEqualByComparingTo("0.50");

        Preco duplicado = new Preco(persistida, ModalidadePagamento.DINHEIRO, new BigDecimal("9.00"));
        assertThatThrownBy(() -> precoRepository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void devePermitirAlternarDisponibilidadeManualSemEstoqueQuantitativo() {
        Categoria aguas = categoriaRepository.save(
                new Categoria("aguas-teste", "Águas", null, 3));

        Produto agua = produtoRepository.saveAndFlush(new Produto(
                aguas,
                "Água sem Gás 500ml",
                null,
                DisponibilidadeProduto.INDISPONIVEL,
                RestricaoRegulamentar.NENHUMA));

        assertThat(agua.isDisponivel()).isFalse();
        assertThat(produtoRepository.findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto.INDISPONIVEL))
                .extracting(Produto::getNome)
                .contains("Água sem Gás 500ml");

        agua.marcarComoDisponivel();
        produtoRepository.saveAndFlush(agua);

        assertThat(agua.isDisponivel()).isTrue();
        assertThat(produtoRepository.findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto.DISPONIVEL))
                .extracting(Produto::getNome)
                .contains("Água sem Gás 500ml");

        agua.marcarComoIndisponivel();
        produtoRepository.saveAndFlush(agua);
        assertThat(agua.getDisponibilidade()).isEqualTo(DisponibilidadeProduto.INDISPONIVEL);
    }

    @Test
    void deveExcluirTabacoDeConsultasPublicasEValidarInvariantesDeDominio() {
        Categoria geral = categoriaRepository.save(
                new Categoria("geral-teste", "Geral", null, 4));

        Produto refrigerante = produtoRepository.saveAndFlush(new Produto(
                geral,
                "Coca-Cola 2L",
                null,
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA));

        Produto tabacoInterno = produtoRepository.saveAndFlush(new Produto(
                geral,
                "Item Restrito Interno",
                null,
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.TABACO));

        assertThat(refrigerante.isVisivelNoCatalogoPublico()).isTrue();
        assertThat(tabacoInterno.isVisivelNoCatalogoPublico()).isFalse();

        List<Produto> publicos = produtoRepository
                .findByAtivoTrueAndRestricaoRegulamentarNotOrderByNomeAsc(RestricaoRegulamentar.TABACO);
        assertThat(publicos)
                .extracting(Produto::getNome)
                .contains("Coca-Cola 2L")
                .doesNotContain("Item Restrito Interno");

        assertThatThrownBy(() -> refrigerante.adicionarApresentacao(
                "INVALIDA", TipoApresentacao.UNIDADE, "Inválida", 0))
                .isInstanceOf(IllegalArgumentException.class);

        Apresentacao valida = refrigerante.adicionarApresentacao(
                "COCA-VALIDA-UN", TipoApresentacao.UNIDADE, "Garrafa 2L", 1);
        assertThatThrownBy(() -> valida.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
