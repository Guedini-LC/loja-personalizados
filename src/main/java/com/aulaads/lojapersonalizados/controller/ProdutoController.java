
package com.aulaads.lojapersonalizados.controller;

import com.aulaads.lojapersonalizados.model.Produto;
import com.aulaads.lojapersonalizados.model.ProdutoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // Lista todos os produtos cadastrados
    @GetMapping("/produtos")
    public String listarProdutos(Model model) {

        model.addAttribute("produtos", produtoService.listarProdutos());

        return "produtos";
    }

    // Abre o formulario de cadastro
    @GetMapping("/produtos/novo")
    public String novoProduto() {

        return "formulario-produto";
    }

    // Recebe os dados do formulario e cadastra o produto
    @PostMapping("/produtos/salvar")
    public String salvarProduto(
            @RequestParam String nome,
            @RequestParam String categoria,
            @RequestParam String descricao,
            @RequestParam double preco,
            @RequestParam Integer quantidade) {

        Produto produto = new Produto(
            nome, categoria, descricao, preco, quantidade
        );

        produtoService.inserirProduto(produto);

        return "redirect:/produtos";
    }
}
