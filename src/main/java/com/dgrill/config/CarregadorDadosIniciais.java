package com.dgrill.config;

import com.dgrill.entity.Produto;
import com.dgrill.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CarregadorDadosIniciais implements CommandLineRunner {

    private static final int QUANTIDADE_INICIAL = 10;

    private final ProdutoRepository produtoRepository;

    public CarregadorDadosIniciais(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Override
    public void run(String... args) {
        if (produtoRepository.count() > 0) {
            return;
        }
        produtoRepository.saveAll(List.of(
                criarProduto("Lanche No Espeto", "Espetinho", "12.00"),
                criarProduto("D'grill Furioso", "Lanche", "22.00"),
                criarProduto("Hambúrguer D'grill", "Lanche", "18.00"),
                criarProduto("D' na Quebrada", "Lanche", "24.00"),
                criarProduto("Coca Cola", "Bebida", "6.00"),
                criarProduto("D' grill Churras", "Lanche", "26.00"),
                criarProduto("Big D'grill", "Lanche", "28.00"),
                criarProduto("Marmita Tradicional", "Marmita", "20.00"),
                criarProduto("Espetinho de Carne", "Espetinho", "8.00")));
    }

    private Produto criarProduto(String nome, String categoria, String preco) {
        return new Produto(nome, QUANTIDADE_INICIAL, categoria, new BigDecimal(preco));
    }
}
