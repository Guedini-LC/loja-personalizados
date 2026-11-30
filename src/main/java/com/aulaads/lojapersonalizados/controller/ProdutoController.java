
package com.aulaads.lojapersonalizados.controller;

import com.aulaads.lojapersonalizados.model.Produto;
import com.aulaads.lojapersonalizados.model.ProdutoService;

import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // Lista os produtos
    @GetMapping("/produtos")
    public String listarProdutos(
        @RequestParam(required = false) String busca,
        @RequestParam(required = false) String categoria,
        Model model) {

        model.addAttribute("produtos",
            produtoService.listarProdutos(busca, categoria));

        model.addAttribute("categorias",
            produtoService.listarCategorias());

        model.addAttribute("busca", busca);
        model.addAttribute("categoriaSelecionada", categoria);

        return "produtos";
}

    // Abre o formulario
    @GetMapping("/produtos/novo")
    public String novoProduto(Model model) {
        model.addAttribute("destinoFormulario", "/produtos/salvar");
        return "formulario-produto";
    }

    // Cadastra um novo produto
    @PostMapping("/produtos/salvar")
    public String salvarProduto(
            @RequestParam String nome,
            @RequestParam String categoria,
            @RequestParam String descricao,
            @RequestParam BigDecimal preco,
            @RequestParam Integer quantidade,
            Model model) {

        Produto produto = new Produto(
            nome, categoria, descricao, preco, quantidade
        );

        try {
            produtoService.inserirProduto(produto);
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produto", produto);
            model.addAttribute("destinoFormulario", "/produtos/salvar");
        return "formulario-produto";
    }
        return "redirect:/produtos";
    }

    // Abre o formulario para edicao
    @GetMapping("/produtos/{id}/editar")
    public String editarProduto(@PathVariable Long id, Model model) {

        Produto produto = produtoService.buscarProdutoPorId(id);

        if (produto == null) {
            return "redirect:/produtos";
        }

        model.addAttribute("produto", produto);
        model.addAttribute("destinoFormulario", "/produtos/" + id + "/editar");
        return "formulario-produto";
    }

    // Salva as alteracoes do produto
    @PostMapping("/produtos/{id}/editar")
    public String atualizarProduto(
            @PathVariable Long id,
            @RequestParam String nome,
            @RequestParam String categoria,
            @RequestParam String descricao,
            @RequestParam BigDecimal preco,
            @RequestParam Integer quantidade,
            Model model) {

        Produto produto = new Produto(
            id, nome, categoria, descricao, preco, quantidade
        );

        try {
            produtoService.atualizarProduto(produto);
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produto", produto);
            model.addAttribute("destinoFormulario", "/produtos/" + id + "/editar");
            return "formulario-produto";
    }
        return "redirect:/produtos";
    }

  @PostMapping("/produtos/{id}/excluir")
    public String excluirProduto(@PathVariable Long id) {

        try {
            produtoService.excluirProduto(id);
    }   catch (IllegalArgumentException e) {
            return "redirect:/produtos?erro=naoEncontrado";
    }

    return "redirect:/produtos";
}

}
