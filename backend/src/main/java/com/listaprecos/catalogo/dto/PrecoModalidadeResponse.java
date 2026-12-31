package com.listaprecos.catalogo.dto;

import com.listaprecos.catalogo.model.ModalidadePagamento;
import java.math.BigDecimal;

public record PrecoModalidadeResponse(
        ModalidadePagamento modalidade,
        BigDecimal valor) {
}
