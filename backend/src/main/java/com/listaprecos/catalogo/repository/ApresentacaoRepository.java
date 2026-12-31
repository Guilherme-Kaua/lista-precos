package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.Apresentacao;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApresentacaoRepository extends JpaRepository<Apresentacao, Long> {

    Optional<Apresentacao> findByCodigo(String codigo);

    List<Apresentacao> findByProdutoIdOrderByFatorConversaoAscIdAsc(Long produtoId);

    @Query("""
            SELECT DISTINCT a
            FROM Apresentacao a
            JOIN FETCH a.precos pr
            WHERE a.produto.id IN :produtoIds
              AND a.ativa = true
            ORDER BY a.fatorConversao ASC, a.id ASC
            """)
    List<Apresentacao> buscarAtivasComPrecosPorProdutoIds(@Param("produtoIds") Collection<Long> produtoIds);
}
