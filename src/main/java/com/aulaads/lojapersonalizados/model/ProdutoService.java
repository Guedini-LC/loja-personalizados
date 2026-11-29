
package com.aulaads.lojapersonalizados.model;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoDAO produtoDAO;

    public ProdutoService(ProdutoDAO produtoDAO) {
        this.produtoDAO = produtoDAO;
    }

    public void inserirProduto(Produto produto) {
        validarProduto(produto);
        produtoDAO.inserirProduto(produto);
    }

    public List<Produto> listarProdutos() {
        return produtoDAO.listarProdutos();
    }

    public List<Produto> listarProdutos(String busca, String categoria) {
        return produtoDAO.listarProdutos(busca, categoria);
    }

    public List<String> listarCategorias() {
        return produtoDAO.listarCategorias();
    }

    public Produto buscarProdutoPorId(Long id) {
        return produtoDAO.buscarProdutoPorId(id);
    }

    public void atualizarProduto(Produto produto) {

        validarProduto(produto);

        int linhasAfetadas = produtoDAO.atualizarProduto(produto);

        if (linhasAfetadas == 0) {
            throw new IllegalArgumentException(
                "Produto não encontrado para atualização."
            );
        }
    }

    public void excluirProduto(Long id) {

        int linhasAfetadas = produtoDAO.excluirProduto(id);

        if (linhasAfetadas == 0) {
            throw new IllegalArgumentException(
                "Produto não encontrado para exclusão."
            );
        }   
    }

    private void validarProduto(Produto produto) {

        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
    }

        if (produto.getCategoria() == null || produto.getCategoria().isBlank()) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
    }

        if (produto.getPreco() == null ||
                produto.getPreco().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
        "O preço deve ser válido e não negativo."
    );
}

        if (produto.getQuantidade() == null || produto.getQuantidade() < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
    }
}


public void validarQuantidadeVenda(int quantidade) {

    if (quantidade <= 0) {
        throw new IllegalArgumentException(
            "A quantidade da venda deve ser maior que zero."
        );
    }
}

}
