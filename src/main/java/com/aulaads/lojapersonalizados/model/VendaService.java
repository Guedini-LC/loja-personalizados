
package com.aulaads.lojapersonalizados.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

    private final VendaDAO vendaDAO;
    private final ProdutoDAO produtoDAO;
    private final ProdutoService produtoService;

    public VendaService(
            VendaDAO vendaDAO,
            ProdutoDAO produtoDAO,
            ProdutoService produtoService) {

        this.vendaDAO = vendaDAO;
        this.produtoDAO = produtoDAO;
        this.produtoService = produtoService;
    }

    @Transactional
    public Long realizarVenda(
            List<Long> produtoIds,
            List<Integer> quantidades) {

        if (produtoIds == null || quantidades == null ||
                produtoIds.isEmpty() ||
                produtoIds.size() != quantidades.size()) {

            throw new IllegalArgumentException(
                "Informe os produtos e as quantidades."
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        Set<Long> produtosVerificados = new HashSet<>();

        List<Produto> produtosValidados = new ArrayList<>();

        // Primeiro, valida os produtos e calcula o total.
        for (int i = 0; i < produtoIds.size(); i++) {

            Long id = produtoIds.get(i);
            Integer quantidade = quantidades.get(i);

            if (id == null || quantidade == null) {
                throw new IllegalArgumentException(
                    "Produto e quantidade são obrigatórios."
                );
            }

            if (!produtosVerificados.add(id)) {
                throw new IllegalArgumentException(
                    "O mesmo produto não pode aparecer duas vezes na venda."
                );
            }

            produtoService.validarQuantidadeVenda(quantidade);

            Produto produto = produtoDAO.buscarProdutoPorId(id);

            if (produto == null) {
                throw new IllegalArgumentException(
                    "Produto não encontrado."
                );
            }

            if (produto.getQuantidade() < quantidade) {
                throw new IllegalArgumentException(
                    "Estoque insuficiente para: " + produto.getNome()
                );
            }

            produtosValidados.add(produto);

            BigDecimal subtotal = produto.getPreco().multiply(
                BigDecimal.valueOf(quantidade)
            );

            total = total.add(subtotal);
        }

        // Registra a venda.
        Long vendaId = vendaDAO.inserirVenda(total);

        // Registra os itens e desconta o estoque.
        for (int i = 0; i < produtoIds.size(); i++) {

            Long id = produtoIds.get(i);
            int quantidade = quantidades.get(i);

            Produto produto = produtosValidados.get(i);

            int linhasAfetadas = produtoDAO.reduzirEstoque(
                id, quantidade
            );

            if (linhasAfetadas == 0) {
                throw new IllegalArgumentException(
                    "Estoque insuficiente para: " + produto.getNome()
                );
            }

            BigDecimal subtotal = produto.getPreco().multiply(
                BigDecimal.valueOf(quantidade)
            );

            ItemVenda item = new ItemVenda(
                null,
                vendaId,
                id,
                produto.getNome(),
                quantidade,
                produto.getPreco(),
                subtotal
            );

            vendaDAO.inserirItemVenda(item);
        }

        return vendaId;
    }

    public List<Venda> listarVendas() {
        return vendaDAO.listarVendas();
    }

    public List<ItemVenda> listarItensPorVenda(Long vendaId) {
        return vendaDAO.listarItensPorVenda(vendaId);
}

}
