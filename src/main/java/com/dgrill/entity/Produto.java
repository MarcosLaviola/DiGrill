package com.dgrill.entity;

import com.dgrill.exception.EstoqueInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Produto {

    public static final int LIMITE_ESTOQUE_CRITICO = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    protected Produto() {
    }

    public Produto(String nome, int quantidade, String categoria, BigDecimal preco) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.categoria = categoria;
        this.preco = preco;
    }

    public void darBaixa(int quantidadeVendida) {
        if (quantidadeVendida > quantidade) {
            throw new EstoqueInsuficienteException(nome, quantidade, quantidadeVendida);
        }
        quantidade -= quantidadeVendida;
    }

    public void adicionarEstoque(int quantidadeAdicionada) {
        quantidade += quantidadeAdicionada;
    }

    public void definirQuantidade(int novaQuantidade) {
        quantidade = novaQuantidade;
    }

    public boolean isEstoqueCritico() {
        return quantidade <= LIMITE_ESTOQUE_CRITICO;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}
