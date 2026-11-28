
package com.aulaads.lojapersonalizados.model;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProdutoDAO {

    private final JdbcTemplate jdbcTemplate;

    public ProdutoDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

public void inserirProduto(Produto produto) {

    String sql = """
        INSERT INTO produto
        (nome, categoria, descricao, preco, quantidade)
        VALUES (?, ?, ?, ?, ?)
        """;

    jdbcTemplate.update(
        sql,
        produto.getNome(),
        produto.getCategoria(),
        produto.getDescricao(),
        produto.getPreco(),
        produto.getQuantidade()
     );
    }


public List<Produto> listarProdutos() {

    String sql = "SELECT * FROM produto ORDER BY id";

    return jdbcTemplate.query(sql, (rs, rowNum) ->
        new Produto(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("categoria"),
            rs.getString("descricao"),
            rs.getDouble("preco"),
            rs.getInt("quantidade")
        )
    );
}

public Produto buscarProdutoPorId(Long id) {

    String sql = "SELECT * FROM produto WHERE id = ?";

    List<Produto> produtos = jdbcTemplate.query(
        sql,
        (rs, rowNum) -> new Produto(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("categoria"),
            rs.getString("descricao"),
            rs.getDouble("preco"),
            rs.getInt("quantidade")
        ),
        id
    );

    if (produtos.isEmpty()) {
        return null;
    }

    return produtos.get(0);
}

public int atualizarProduto(Produto produto) {

    String sql = """
        UPDATE produto
        SET nome = ?, categoria = ?, descricao = ?,
            preco = ?, quantidade = ?
        WHERE id = ?
        """;

    return jdbcTemplate.update(
        sql,
        produto.getNome(),
        produto.getCategoria(),
        produto.getDescricao(),
        produto.getPreco(),
        produto.getQuantidade(),
        produto.getId()
    );
}

public int excluirProduto(Long id) {

    String sql = "DELETE FROM produto WHERE id = ?";

    return jdbcTemplate.update(sql, id);
}

}
    