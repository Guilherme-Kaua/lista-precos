package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.Categoria;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodigo(String codigo);

    List<Categoria> findByAtivaTrueOrderByOrdemExibicaoAscNomeAsc();

    @Query("""
            SELECT c
            FROM Categoria c
            WHERE c.ativa = true
              AND EXISTS (
                  SELECT 1
                  FROM Produto p
                  WHERE p.categoria = c
                    AND p.ativo = true
                    AND p.restricaoRegulamentar <> :restricaoBloqueada
                    AND EXISTS (
                        SELECT 1
                        FROM Apresentacao a
                        WHERE a.produto = p
                          AND a.ativa = true
                          AND EXISTS (SELECT 1 FROM Preco pr WHERE pr.apresentacao = a)
                    )
              )
            ORDER BY c.ordemExibicao ASC, c.nome ASC, c.id ASC
            """)
    List<Categoria> buscarCategoriasPublicas(@Param("restricaoBloqueada") RestricaoRegulamentar restricaoBloqueada);
}
