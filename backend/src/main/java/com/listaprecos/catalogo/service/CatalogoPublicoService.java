package com.listaprecos.catalogo.service;

import com.listaprecos.catalogo.dto.ApresentacaoPublicaResponse;
import com.listaprecos.catalogo.dto.CatalogoPublicoResponse;
import com.listaprecos.catalogo.dto.CategoriaPublicaResponse;
import com.listaprecos.catalogo.dto.PrecoModalidadeResponse;
import com.listaprecos.catalogo.dto.ProdutoPublicoResponse;
import com.listaprecos.catalogo.model.Apresentacao;
import com.listaprecos.catalogo.model.Categoria;
import com.listaprecos.catalogo.model.Preco;
import com.listaprecos.catalogo.model.Produto;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import com.listaprecos.catalogo.repository.ApresentacaoRepository;
import com.listaprecos.catalogo.repository.CategoriaRepository;
import com.listaprecos.catalogo.repository.ProdutoRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogoPublicoService {

    public static final String AVISO_DISPONIBILIDADE =
            "Disponibilidade sujeita à confirmação física pela loja antes do aceite do pedido.";

    private static final Comparator<Preco> ORDEM_MODALIDADE =
            Comparator.comparingInt(preco -> preco.getModalidadePagamento().getOrdemExibicao());

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final ApresentacaoRepository apresentacaoRepository;

    public CatalogoPublicoService(
            CategoriaRepository categoriaRepository,
            ProdutoRepository produtoRepository,
            ApresentacaoRepository apresentacaoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
        this.apresentacaoRepository = apresentacaoRepository;
    }

    public CatalogoPublicoResponse consultarCatalogo(String categoria, String busca) {
        String categoriaNormalizada = normalizarFiltro(categoria);
        boolean filtrarCategoria = !categoriaNormalizada.isEmpty();
        String padraoBusca = montarPadraoBusca(busca);

        List<CategoriaPublicaResponse> categorias = listarCategoriasPublicas();
        List<Produto> produtos = produtoRepository.buscarProdutosPublicos(
                RestricaoRegulamentar.TABACO,
                filtrarCategoria,
                categoriaNormalizada,
                padraoBusca);

        if (produtos.isEmpty()) {
            return new CatalogoPublicoResponse(AVISO_DISPONIBILIDADE, categorias, List.of(), 0);
        }

        List<Long> produtoIds = produtos.stream().map(Produto::getId).toList();
        Map<Long, List<Apresentacao>> apresentacoesPorProduto = agruparApresentacoesPorProduto(produtoIds);

        List<ProdutoPublicoResponse> produtosResponse = produtos.stream()
                .map(produto -> mapearProduto(
                        produto,
                        apresentacoesPorProduto.getOrDefault(produto.getId(), List.of())))
                .toList();

        return new CatalogoPublicoResponse(
                AVISO_DISPONIBILIDADE,
                categorias,
                produtosResponse,
                produtosResponse.size());
    }

    public List<CategoriaPublicaResponse> listarCategoriasPublicas() {
        return categoriaRepository.buscarCategoriasPublicas(RestricaoRegulamentar.TABACO).stream()
                .map(this::mapearCategoria)
                .toList();
    }

    public Optional<ProdutoPublicoResponse> buscarProdutoPublicoPorId(Long id) {
        return produtoRepository.buscarProdutoPublicoPorId(id, RestricaoRegulamentar.TABACO)
                .map(produto -> {
                    Map<Long, List<Apresentacao>> apresentacoes = agruparApresentacoesPorProduto(List.of(produto.getId()));
                    return mapearProduto(produto, apresentacoes.getOrDefault(produto.getId(), List.of()));
                });
    }

    private Map<Long, List<Apresentacao>> agruparApresentacoesPorProduto(List<Long> produtoIds) {
        List<Apresentacao> apresentacoes = apresentacaoRepository.buscarAtivasComPrecosPorProdutoIds(produtoIds);
        Map<Long, Map<Long, Apresentacao>> porProdutoEId = new LinkedHashMap<>();
        for (Apresentacao apresentacao : apresentacoes) {
            Long produtoId = apresentacao.getProduto().getId();
            porProdutoEId
                    .computeIfAbsent(produtoId, ignored -> new LinkedHashMap<>())
                    .putIfAbsent(apresentacao.getId(), apresentacao);
        }
        Map<Long, List<Apresentacao>> agrupado = new LinkedHashMap<>();
        porProdutoEId.forEach((produtoId, mapaApresentacoes) ->
                agrupado.put(produtoId, List.copyOf(mapaApresentacoes.values())));
        return agrupado;
    }

    private CategoriaPublicaResponse mapearCategoria(Categoria categoria) {
        return new CategoriaPublicaResponse(
                categoria.getId(),
                categoria.getCodigo(),
                categoria.getNome(),
                categoria.getSubtitulo(),
                categoria.getOrdemExibicao());
    }

    private ProdutoPublicoResponse mapearProduto(Produto produto, List<Apresentacao> apresentacoes) {
        List<ApresentacaoPublicaResponse> apresentacoesResponse = apresentacoes.stream()
                .map(this::mapearApresentacao)
                .toList();

        return new ProdutoPublicoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getImagemUrl(),
                mapearCategoria(produto.getCategoria()),
                produto.getDisponibilidade(),
                produto.isDisponivel(),
                apresentacoesResponse);
    }

    private ApresentacaoPublicaResponse mapearApresentacao(Apresentacao apresentacao) {
        List<PrecoModalidadeResponse> precos = apresentacao.getPrecos().stream()
                .sorted(ORDEM_MODALIDADE)
                .map(preco -> new PrecoModalidadeResponse(preco.getModalidadePagamento(), preco.getValor()))
                .toList();

        return new ApresentacaoPublicaResponse(
                apresentacao.getId(),
                apresentacao.getCodigo(),
                apresentacao.getTipo(),
                apresentacao.getRotulo(),
                apresentacao.getFatorConversao(),
                precos);
    }

    private static String normalizarFiltro(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    private static String montarPadraoBusca(String busca) {
        String termo = normalizarFiltro(busca);
        if (termo.isEmpty()) {
            return "%";
        }
        String escapado = termo
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escapado + "%";
    }
}
