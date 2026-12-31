package com.listaprecos.catalogo.model;

public enum ModalidadePagamento {
    DINHEIRO(1),
    PIX(2),
    DEBITO(3),
    CREDITO(4);

    private final int ordemExibicao;

    ModalidadePagamento(int ordemExibicao) {
        this.ordemExibicao = ordemExibicao;
    }

    public int getOrdemExibicao() {
        return ordemExibicao;
    }
}
