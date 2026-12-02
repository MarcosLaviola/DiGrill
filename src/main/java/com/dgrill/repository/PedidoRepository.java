package com.dgrill.repository;

import com.dgrill.entity.Pedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("""
            select p from Pedido p
            where p.realizadoEm >= :inicio and p.realizadoEm < :fim
            order by p.realizadoEm desc
            """)
    List<Pedido> buscarNoPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
