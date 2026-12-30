package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.DisponibilidadeProduto;
import com.listaprecos.catalogo.model.Produto;
import com.listaprecos.catalogo.model.RestricaoRegulamentar;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByDisponibilidadeOrderByNomeAsc(DisponibilidadeProduto disponibilidade);

    List<Produto> findByAtivoTrueAndRestricaoRegulamentarNotOrderByNomeAsc(
            RestricaoRegulamentar restricaoExcluida);

    boolean existsByRestricaoRegulamentar(RestricaoRegulamentar restricaoRegulamentar);
}
