package com.listaprecos.catalogo;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CatalogoMigrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveCriarTabelasDoCatalogoComV1SemColunasDeEstoqueQuantitativo() throws Exception {
        Set<String> tabelas = new HashSet<>();
        Set<String> colunasDoCatalogo = new HashSet<>();
        Integer tipoSqlValorPreco = null;
        Integer escalaValorPreco = null;

        try (Connection connection = dataSource.getConnection()) {
            String schema = connection.getSchema();
            DatabaseMetaData meta = connection.getMetaData();

            try (ResultSet rs = meta.getTables(null, schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tabelas.add(rs.getString("TABLE_NAME").toLowerCase(Locale.ROOT));
                }
            }

            for (String tabela : Set.of("categoria", "produto", "apresentacao", "preco")) {
                try (ResultSet cols = meta.getColumns(null, schema, tabela, "%")) {
                    while (cols.next()) {
                        String nomeColuna = cols.getString("COLUMN_NAME").toLowerCase(Locale.ROOT);
                        colunasDoCatalogo.add(tabela + "." + nomeColuna);
                        if ("preco".equals(tabela) && "valor".equals(nomeColuna)) {
                            tipoSqlValorPreco = cols.getInt("DATA_TYPE");
                            escalaValorPreco = cols.getInt("DECIMAL_DIGITS");
                        }
                    }
                }
            }
        }

        assertThat(tabelas).contains("categoria", "produto", "apresentacao", "preco");

        assertThat(colunasDoCatalogo)
                .noneMatch(col -> col.contains("estoque")
                        || col.contains("stock")
                        || col.contains("reserva")
                        || col.contains("quantidade"));

        assertThat(tipoSqlValorPreco)
                .as("Coluna preco.valor deve usar NUMERIC/DECIMAL e nunca FLOAT/DOUBLE")
                .isIn(Types.NUMERIC, Types.DECIMAL);
        assertThat(escalaValorPreco).isEqualTo(2);
    }

    @Test
    void naoDeveAplicarSeedDeDesenvolvimentoQuandoProfileDevNaoEstaAtivo() {
        Integer totalCategorias = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categoria", Integer.class);
        Integer totalProdutos = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM produto", Integer.class);

        assertThat(totalCategorias).isZero();
        assertThat(totalProdutos).isZero();
    }
}
