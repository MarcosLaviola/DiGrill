package com.dgrill.repository;

import com.dgrill.entity.Produto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAllByOrderByIdAsc();

    List<Produto> findByNomeContainingIgnoreCaseOrCategoriaContainingIgnoreCaseOrderByIdAsc(
            String nome, String categoria);

    long countByQuantidadeLessThanEqual(int quantidade);

    @Query("select coalesce(sum(p.quantidade), 0L) from Produto p")
    long somarQuantidades();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> buscarParaAtualizacao(@Param("id") Long id);
}
