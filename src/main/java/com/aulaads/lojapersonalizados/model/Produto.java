
package com.aulaads.lojapersonalizados.model;

import java.math.BigDecimal;

public class Produto {

    private Long id;
    private String nome;
    private String categoria;
    private String descricao;
    private BigDecimal preco;
    private Integer quantidade;

public Produto(String nome, String categoria, String descricao,
               BigDecimal preco, Integer quantidade) {
    this.nome = nome;
    this.categoria = categoria;
    this.descricao = descricao;
    this.preco = preco;
    this.quantidade = quantidade;
}

public Produto(Long id, String nome, String categoria,
               String descricao, BigDecimal preco, Integer quantidade) {
    this(nome, categoria, descricao, preco, quantidade);
    this.id = id;
}

public Long getId() {
    return id;
}

public String getNome() {
    return nome;
}

public String getCategoria() {
    return categoria;
}

public String getDescricao() {
    return descricao;
}

public BigDecimal getPreco() {
    return preco;
}

public Integer getQuantidade() {
    return quantidade;
}

}
