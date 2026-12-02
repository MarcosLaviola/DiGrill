package com.dgrill.service;

import com.dgrill.dto.PedidoForm;
import com.dgrill.entity.Pedido;
import com.dgrill.entity.Produto;
import com.dgrill.exception.RegraDeNegocioException;
import com.dgrill.repository.PedidoRepository;
import com.dgrill.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoService(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pedido registrar(PedidoForm form) {
        Produto produto = produtoRepository.buscarParaAtualizacao(form.getProdutoId())
                .orElseThrow(() -> new RegraDeNegocioException("Produto não encontrado."));
        produto.darBaixa(form.getQuantidade());
        return pedidoRepository.save(new Pedido(produto, form.getQuantidade()));
    }
}
