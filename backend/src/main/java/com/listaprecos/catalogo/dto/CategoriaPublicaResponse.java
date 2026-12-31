package com.listaprecos.catalogo.dto;

public record CategoriaPublicaResponse(
        Long id,
        String codigo,
        String nome,
        String subtitulo,
        Integer ordemExibicao) {
}
