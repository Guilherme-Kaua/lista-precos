package com.listaprecos.catalogo.dto;

import com.listaprecos.catalogo.model.TipoApresentacao;
import java.util.List;

public record ApresentacaoPublicaResponse(
        Long id,
        String codigo,
        TipoApresentacao tipo,
        String rotulo,
        Integer fatorConversao,
        List<PrecoModalidadeResponse> precos) {
}
