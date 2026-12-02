package com.dgrill.service;

import com.dgrill.dto.MetricasEstoque;
import com.dgrill.dto.ProdutoForm;
import com.dgrill.entity.Produto;
import com.dgrill.exception.RegraDeNegocioException;
import com.dgrill.repository.ProdutoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private static final int LIMITE_ESTOQUE = 100_000;

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<Produto> listar(String busca) {
        if (busca == null || busca.isBlank()) {
            return produtoRepository.findAllByOrderByIdAsc();
        }
        String termo = busca.trim();
        return produtoRepository.findByNomeContainingIgnoreCaseOrCategoriaContainingIgnoreCaseOrderByIdAsc(
                termo, termo);
    }

    @Transactional(readOnly = true)
    public List<Produto> listarOrdenadosPorNome() {
        return produtoRepository.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public MetricasEstoque calcularMetricas() {
        return new MetricasEstoque(
                produtoRepository.count(),
                produtoRepository.countByQuantidadeLessThanEqual(Produto.LIMITE_ESTOQUE_CRITICO),
                produtoRepository.somarQuantidades());
    }

    @Transactional
    public Produto cadastrar(ProdutoForm form) {
        Produto produto = new Produto(
                form.getNome().trim(),
                form.getQuantidade(),
                form.getCategoria().trim(),
                form.getPreco());
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto adicionarEstoque(Long id, Integer quantidade) {
        validarQuantidade(quantidade, 1);
        Produto produto = buscarParaAtualizacao(id);
        if (produto.getQuantidade() + quantidade > LIMITE_ESTOQUE) {
            throw new RegraDeNegocioException(
                    "O estoque de \"%s\" não pode passar de %d unidades.".formatted(produto.getNome(), LIMITE_ESTOQUE));
        }
        produto.adicionarEstoque(quantidade);
        return produto;
    }

    @Transactional
    public Produto removerEstoque(Long id, Integer quantidade) {
        validarQuantidade(quantidade, 1);
        Produto produto = buscarParaAtualizacao(id);
        produto.darBaixa(quantidade);
        return produto;
    }

    @Transactional
    public Produto definirQuantidade(Long id, Integer quantidade) {
        validarQuantidade(quantidade, 0);
        Produto produto = buscarParaAtualizacao(id);
        produto.definirQuantidade(quantidade);
        return produto;
    }

    private Produto buscarParaAtualizacao(Long id) {
        return produtoRepository.buscarParaAtualizacao(id)
                .orElseThrow(() -> new RegraDeNegocioException("Produto não encontrado."));
    }

    private void validarQuantidade(Integer quantidade, int minimo) {
        if (quantidade == null || quantidade < minimo || quantidade > LIMITE_ESTOQUE) {
            throw new RegraDeNegocioException(
                    "Informe uma quantidade entre %d e %d.".formatted(minimo, LIMITE_ESTOQUE));
        }
    }
}
