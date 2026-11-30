
package com.aulaads.lojapersonalizados.controller;

import com.aulaads.lojapersonalizados.model.Produto;
import com.aulaads.lojapersonalizados.model.ProdutoService;
import com.aulaads.lojapersonalizados.model.VendaService;

import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CarrinhoController {

    private final ProdutoService produtoService;
    private final VendaService vendaService;

    public CarrinhoController(
            ProdutoService produtoService,
            VendaService vendaService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> obterCarrinho(HttpSession session) {

        Map<Long, Integer> carrinho =
                (Map<Long, Integer>) session.getAttribute("carrinho");

        if (carrinho == null) {
            carrinho = new LinkedHashMap<>();
            session.setAttribute("carrinho", carrinho);
        }

        return carrinho;
    }

    @PostMapping("/carrinho/adicionar")
    public String adicionar(
            @RequestParam Long produtoId,
            @RequestParam(defaultValue = "1") Integer quantidade,
            HttpSession session,
            Model model) {

        Produto produto = produtoService.buscarProdutoPorId(produtoId);

        if (produto == null || quantidade == null || quantidade <= 0) {
            return "redirect:/?erro=produto";
        }

        Map<Long, Integer> carrinho = obterCarrinho(session);

        int quantidadeAtual = carrinho.getOrDefault(produtoId, 0);

        long novaQuantidade = (long) quantidadeAtual + quantidade;

        if (novaQuantidade > produto.getQuantidade()) {
            return "redirect:/?erro=estoque";
        }

        carrinho.put(produtoId, (int) novaQuantidade);

        return "redirect:/carrinho";
    }

    @GetMapping("/carrinho")
    public String visualizar(HttpSession session, Model model) {

        Map<Long, Integer> carrinho = obterCarrinho(session);

        List<Map<String, Object>> itens = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entrada : carrinho.entrySet()) {

            Produto produto =
                    produtoService.buscarProdutoPorId(entrada.getKey());

            if (produto == null) {
                continue;
            }

            Integer quantidade = entrada.getValue();

            BigDecimal subtotal = produto.getPreco().multiply(
                    BigDecimal.valueOf(quantidade));

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("id", produto.getId());
            item.put("nome", produto.getNome());
            item.put("quantidade", quantidade);
            item.put("preco", produto.getPreco());
            item.put("subtotal", subtotal);

            itens.add(item);
            total = total.add(subtotal);
        }

        model.addAttribute("itens", itens);
        model.addAttribute("total", total);

        return "carrinho";
    }

    @PostMapping("/carrinho/remover")
    public String remover(
            @RequestParam Long produtoId,
            HttpSession session) {

        obterCarrinho(session).remove(produtoId);

        return "redirect:/carrinho";
    }

    @PostMapping("/carrinho/finalizar")
    public String finalizar(
            HttpSession session,
            Model model) {

        Map<Long, Integer> carrinho = obterCarrinho(session);

        if (carrinho.isEmpty()) {
            return "redirect:/carrinho";
        }

        List<Long> ids = new ArrayList<>(carrinho.keySet());
        List<Integer> quantidades =
                new ArrayList<>(carrinho.values());

        try {
            Long vendaId = vendaService.realizarVenda(ids, quantidades);

            session.removeAttribute("carrinho");

            return "redirect:/carrinho?sucesso=" + vendaId;

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return visualizar(session, model);
        }
    }
}
