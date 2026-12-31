package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.DisponibilidadeProduto;
import com.listaprecos.catalogo.model.Produto;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto disponibilidade);

    List<Produto> findByAtivoTrueAndRestricaoRegulamentarNotOrderByNomeAsc(
            RestricaoRegulamentar restricaoExcluida);

    boolean existsByRestricaoRegulamentar(RestricaoRegulamentar restricaoRegulamentar);

    @Query("""
            SELECT p
            FROM Produto p
            JOIN FETCH p.categoria c
            WHERE p.ativo = true
              AND c.ativa = true
              AND p.restricaoRegulamentar <> :restricaoBloqueada
              AND EXISTS (
                  SELECT 1
                  FROM Apresentacao a
                  WHERE a.produto = p
                    AND a.ativa = true
                    AND EXISTS (SELECT 1 FROM Preco pr WHERE pr.apresentacao = a)
              )
              AND (:filtrarCategoria = false OR LOWER(c.codigo) = :categoriaCodigo)
              AND LOWER(p.nome) LIKE :padraoBusca ESCAPE '!'
            ORDER BY c.ordemExibicao ASC, c.nome ASC, p.nome ASC, p.id ASC
            """)
    List<Produto> buscarProdutosPublicos(
            @Param("restricaoBloqueada") RestricaoRegulamentar restricaoBloqueada,
            @Param("filtrarCategoria") boolean filtrarCategoria,
            @Param("categoriaCodigo") String categoriaCodigo,
            @Param("padraoBusca") String padraoBusca);

    @Query("""
            SELECT p
            FROM Produto p
            JOIN FETCH p.categoria c
            WHERE p.id = :id
              AND p.ativo = true
              AND c.ativa = true
              AND p.restricaoRegulamentar <> :restricaoBloqueada
              AND EXISTS (
                  SELECT 1
                  FROM Apresentacao a
                  WHERE a.produto = p
                    AND a.ativa = true
                    AND EXISTS (SELECT 1 FROM Preco pr WHERE pr.apresentacao = a)
              )
            """)
    Optional<Produto> buscarProdutoPublicoPorId(
            @Param("id") Long id,
            @Param("restricaoBloqueada") RestricaoRegulamentar restricaoBloqueada);
}
