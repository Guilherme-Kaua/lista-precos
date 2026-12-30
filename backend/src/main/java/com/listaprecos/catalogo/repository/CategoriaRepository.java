package com.listaprecos.catalogo.repository;

import com.listaprecos.catalogo.model.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByCodigo(String codigo);

    List<Categoria> findByAtivaTrueOrderByOrdemExibicaoAscNomeAsc();
}
