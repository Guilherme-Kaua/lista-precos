package com.listaprecos.catalogo.controller;

import com.listaprecos.catalogo.dto.CatalogoPublicoResponse;
import com.listaprecos.catalogo.dto.CategoriaPublicaResponse;
import com.listaprecos.catalogo.dto.ProdutoPublicoResponse;
import com.listaprecos.catalogo.service.CatalogoPublicoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogo")
public class CatalogoPublicoController {

    private final CatalogoPublicoService catalogoPublicoService;

    public CatalogoPublicoController(CatalogoPublicoService catalogoPublicoService) {
        this.catalogoPublicoService = catalogoPublicoService;
    }

    @GetMapping
    public CatalogoPublicoResponse listarCatalogo(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String busca) {
        return catalogoPublicoService.consultarCatalogo(categoria, busca);
    }

    @GetMapping("/categorias")
    public List<CategoriaPublicaResponse> listarCategorias() {
        return catalogoPublicoService.listarCategoriasPublicas();
    }

    @GetMapping("/produtos/{id}")
    public ResponseEntity<ProdutoPublicoResponse> buscarProdutoPorId(@PathVariable Long id) {
        return catalogoPublicoService.buscarProdutoPublicoPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
