
package com.aulaads.lojapersonalizados.model;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoDAO produtoDAO;

    public ProdutoService(ProdutoDAO produtoDAO) {
        this.produtoDAO = produtoDAO;
    }

    public void inserirProduto(Produto produto) {
        produtoDAO.inserirProduto(produto);
    }

    public List<Produto> listarProdutos() {
        return produtoDAO.listarProdutos();
    }

    public Produto buscarProdutoPorId(Long id) {
        return produtoDAO.buscarProdutoPorId(id);
    }

    public void atualizarProduto(Produto produto) {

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
}
