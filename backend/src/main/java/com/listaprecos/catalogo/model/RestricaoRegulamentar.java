package com.listaprecos.catalogo.model;

public enum RestricaoRegulamentar {
    NENHUMA,
    ALCOOL,
    TABACO;

    public boolean isPermitidoNoCatalogoPublico() {
        return this != TABACO;
    }
}
