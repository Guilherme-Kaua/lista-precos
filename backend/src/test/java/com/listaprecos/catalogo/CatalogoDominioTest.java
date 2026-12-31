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
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CatalogoDominioTest {

    @Test
    void deveAtualizarPrecoExistenteSemDuplicarEValidarCamposDeDominio() {
        Categoria categoria = new Categoria("  bebidas  ", "  Bebidas  ", "Geladas", 1);
        assertThat(categoria.getCodigo()).isEqualTo("bebidas");
        assertThat(categoria.getNome()).isEqualTo("Bebidas");
        assertThat(categoria.getSubtitulo()).isEqualTo("Geladas");
        assertThat(categoria.getOrdemExibicao()).isEqualTo(1);
        assertThat(categoria.getAtiva()).isTrue();

        Produto produto = new Produto(
                categoria,
                "  Guaraná 2L  ",
                "Garrafa PET 2L",
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA);
        assertThat(produto.getCategoria()).isEqualTo(categoria);
        assertThat(produto.getNome()).isEqualTo("Guaraná 2L");
        assertThat(produto.getDescricao()).isEqualTo("Garrafa PET 2L");
        assertThat(produto.getImagemUrl()).isNull();
        assertThat(produto.getAtivo()).isTrue();
        assertThat(produto.getRestricaoRegulamentar()).isEqualTo(RestricaoRegulamentar.NENHUMA);

        Apresentacao unidade = produto.adicionarApresentacao(
                "  GUARANA-2L-UN  ",
                TipoApresentacao.UNIDADE,
                "  Garrafa 2L  ",
                1);
        assertThat(produto.getApresentacoes()).hasSize(1);
        assertThat(unidade.getProduto()).isEqualTo(produto);
        assertThat(unidade.getCodigo()).isEqualTo("GUARANA-2L-UN");
        assertThat(unidade.getRotulo()).isEqualTo("Garrafa 2L");
        assertThat(unidade.getAtiva()).isTrue();
        assertThat(unidade.obterValorPara(ModalidadePagamento.PIX)).isEmpty();

        Preco precoInicial = unidade.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("9.5"));
        assertThat(precoInicial.getApresentacao()).isEqualTo(unidade);
        assertThat(precoInicial.getValor()).isEqualByComparingTo("9.50");
        assertThat(precoInicial.getValor().scale()).isEqualTo(2);

        Preco precoAtualizado = unidade.definirPreco(ModalidadePagamento.DINHEIRO, new BigDecimal("10.00"));
        assertThat(precoAtualizado).isSameAs(precoInicial);
        assertThat(unidade.getPrecos()).hasSize(1);
        assertThat(unidade.obterValorPara(ModalidadePagamento.DINHEIRO)).contains(new BigDecimal("10.00"));
    }

    @Test
    void deveRejeitarDadosObrigatoriosVaziosOuNulos() {
        Categoria categoria = new Categoria("refri", "Refrigerantes", null, 1);
        Produto produto = new Produto(
                categoria,
                "Sprite 2L",
                null,
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA);

        assertThatThrownBy(() -> new Categoria("   ", "Nome", null, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Produto(
                categoria,
                "   ",
                null,
                DisponibilidadeProduto.DISPONIVEL,
                RestricaoRegulamentar.NENHUMA))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> produto.adicionarApresentacao("   ", TipoApresentacao.UNIDADE, "Unidade", 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> produto.adicionarApresentacao("COD", TipoApresentacao.UNIDADE, "   ", 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveManterOrdemExplicitaDeExibicaoDasModalidadesDePagamento() {
        assertThat(ModalidadePagamento.DINHEIRO.getOrdemExibicao())
                .isLessThan(ModalidadePagamento.PIX.getOrdemExibicao());
        assertThat(ModalidadePagamento.PIX.getOrdemExibicao())
                .isLessThan(ModalidadePagamento.DEBITO.getOrdemExibicao());
        assertThat(ModalidadePagamento.DEBITO.getOrdemExibicao())
                .isLessThan(ModalidadePagamento.CREDITO.getOrdemExibicao());
    }
}
