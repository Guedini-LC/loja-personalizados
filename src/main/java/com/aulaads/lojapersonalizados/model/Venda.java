
package com.aulaads.lojapersonalizados.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Venda {

    private Long id;
    private LocalDateTime dataVenda;
    private BigDecimal total;

    public Venda(Long id, LocalDateTime dataVenda, BigDecimal total) {
        this.id = id;
        this.dataVenda = dataVenda;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataVenda() {
        return dataVenda;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
