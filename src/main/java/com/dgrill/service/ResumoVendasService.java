package com.dgrill.service;

import com.dgrill.dto.ResumoVendas;
import com.dgrill.dto.ResumoVendas.Movimentacao;
import com.dgrill.entity.Pedido;
import com.dgrill.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumoVendasService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final PedidoRepository pedidoRepository;

    public ResumoVendasService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public ResumoVendas resumirDoDia() {
        LocalDate hoje = LocalDate.now();
        List<Pedido> pedidos = pedidoRepository.buscarNoPeriodo(
                hoje.atStartOfDay(), hoje.plusDays(1).atStartOfDay());

        long itensVendidos = pedidos.stream().mapToLong(Pedido::getQuantidade).sum();
        BigDecimal faturamento = pedidos.stream()
                .map(Pedido::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Movimentacao> movimentacoes = pedidos.stream().map(this::paraMovimentacao).toList();

        return new ResumoVendas(hoje.format(FORMATO_DATA), pedidos.size(), itensVendidos, faturamento, movimentacoes);
    }

    private Movimentacao paraMovimentacao(Pedido pedido) {
        return new Movimentacao(
                pedido.getRealizadoEm().format(FORMATO_HORA),
                pedido.getProduto().getNome(),
                pedido.getQuantidade(),
                pedido.getValorTotal());
    }
}
