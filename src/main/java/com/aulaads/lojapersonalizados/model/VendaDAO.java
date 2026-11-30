
package com.aulaads.lojapersonalizados.model;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendaDAO {

    private final JdbcTemplate jdbcTemplate;

    public VendaDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long inserirVenda(BigDecimal total) {

        String sql = """
            INSERT INTO venda (total)
            VALUES (?)
            RETURNING id
            """;

        return jdbcTemplate.queryForObject(
            sql,
            Long.class,
            total
        );
    }

    public void inserirItemVenda(ItemVenda item) {

        String sql = """
            INSERT INTO item_venda
            (venda_id, produto_id, nome_produto,
             quantidade, preco_unitario, subtotal)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            item.getVendaId(),
            item.getProdutoId(),
            item.getNomeProduto(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            item.getSubtotal()
        );
    }

    public List<Venda> listarVendas() {

        String sql = "SELECT * FROM venda ORDER BY id DESC";

        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> new Venda(
                rs.getLong("id"),
                rs.getTimestamp("data_venda").toLocalDateTime(),
                rs.getBigDecimal("total")
            )
        );
    }


public List<ItemVenda> listarItensPorVenda(Long vendaId) {

    String sql = """
        SELECT * FROM item_venda
        WHERE venda_id = ?
        ORDER BY id
        """;

    return jdbcTemplate.query(
        sql,
        (rs, rowNum) -> new ItemVenda(
            rs.getLong("id"),
            rs.getLong("venda_id"),
            rs.getObject("produto_id", Long.class),
            rs.getString("nome_produto"),
            rs.getInt("quantidade"),
            rs.getBigDecimal("preco_unitario"),
            rs.getBigDecimal("subtotal")
        ),
        vendaId
    );
}

}
