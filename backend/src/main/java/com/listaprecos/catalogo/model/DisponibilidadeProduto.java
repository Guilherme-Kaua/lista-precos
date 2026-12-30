package com.listaprecos.catalogo.model;

public enum DisponibilidadeProduto {
    DISPONIVEL,
    INDISPONIVEL;

    public boolean isDisponivel() {
        return this == DISPONIVEL;
    }
}
