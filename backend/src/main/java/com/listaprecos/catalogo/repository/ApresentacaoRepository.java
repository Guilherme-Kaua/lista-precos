package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.Apresentacao;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApresentacaoRepository extends JpaRepository<Apresentacao, Long> {

    Optional<Apresentacao> findByCodigo(String codigo);

    List<Apresentacao> findByProdutoIdOrderByFatorConversaoAscIdAsc(Long produtoId);
}
