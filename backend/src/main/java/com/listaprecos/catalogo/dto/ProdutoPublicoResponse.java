package com.listaprecos.catalogo.dto;

import com.listaprecos.catalogo.model.DisponibilidadeProduto;
import java.util.List;

public record ProdutoPublicoResponse(
        Long id,
        String nome,
        String descricao,
        String imagemUrl,
        CategoriaPublicaResponse categoria,
        DisponibilidadeProduto disponibilidade,
        boolean podeSerPedido,
        List<ApresentacaoPublicaResponse> apresentacoes) {
}
