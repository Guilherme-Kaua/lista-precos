package com.listaprecos.catalogo.dto;

import java.util.List;

public record CatalogoPublicoResponse(
        String avisoDisponibilidade,
        List<CategoriaPublicaResponse> categorias,
        List<ProdutoPublicoResponse> produtos,
        int totalProdutos) {
}
