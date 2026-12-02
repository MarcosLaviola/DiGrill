package com.dgrill.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumoVendas(
        String data,
        long totalPedidos,
        long itensVendidos,
        BigDecimal faturamento,
        List<Movimentacao> movimentacoes) {

    public record Movimentacao(String horario, String produto, int quantidade, BigDecimal valor) {
    }
}
