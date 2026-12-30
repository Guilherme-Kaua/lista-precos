package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.ModalidadePagamento;
import com.listaprecos.catalogo.model.Preco;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrecoRepository extends JpaRepository<Preco, Long> {

    List<Preco> findByApresentacaoIdOrderByModalidadePagamentoAsc(Long apresentacaoId);

    Optional<Preco> findByApresentacaoIdAndModalidadePagamento(
            Long apresentacaoId,
            ModalidadePagamento modalidadePagamento);
}
