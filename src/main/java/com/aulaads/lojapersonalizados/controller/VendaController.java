
package com.aulaads.lojapersonalizados.controller;

import com.aulaads.lojapersonalizados.model.ProdutoService;
import com.aulaads.lojapersonalizados.model.VendaService;
import com.aulaads.lojapersonalizados.model.Venda;
import com.aulaads.lojapersonalizados.model.ItemVenda;

import java.util.List;
import java.util.Map;
import java.util.HashMap;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VendaController {

    private final VendaService vendaService;
    private final ProdutoService produtoService;

    public VendaController(
            VendaService vendaService,
            ProdutoService produtoService) {

        this.vendaService = vendaService;
        this.produtoService = produtoService;
    }

    @GetMapping("/vendas/novo")
    public String novaVenda(Model model) {

        model.addAttribute("produtos",
                produtoService.listarProdutos());

        return "formulario-venda";
    }

    @PostMapping("/vendas/salvar")
    public String salvarVenda(
            @RequestParam List<Long> produtoIds,
            @RequestParam List<Integer> quantidades,
            Model model) {

        try {
            Long vendaId = vendaService.realizarVenda(
                    produtoIds, quantidades
            );

            return "redirect:/vendas/novo?sucesso=" + vendaId;

        } catch (IllegalArgumentException e) {

            model.addAttribute("erro", e.getMessage());

            model.addAttribute("produtos",
                    produtoService.listarProdutos());

            return "formulario-venda";
        }
    }

@GetMapping("/vendas")
public String listarVendas(Model model) {

    List<Venda> vendas = vendaService.listarVendas();

    Map<Long, List<ItemVenda>> itensPorVenda = new HashMap<>();

    for (Venda venda : vendas) {
        itensPorVenda.put(
            venda.getId(),
            vendaService.listarItensPorVenda(venda.getId())
        );
    }

    model.addAttribute("vendas", vendas);
    model.addAttribute("itensPorVenda", itensPorVenda);

    return "historico-vendas";
}

}
