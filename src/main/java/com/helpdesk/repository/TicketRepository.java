package com.helpdesk.repository;

import com.helpdesk.entity.Ticket;
import com.helpdesk.enums.EstadoTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCreadoPorIdOrderByCreadoEnDesc(Long usuarioId);

    Page<Ticket> findAllByOrderByCreadoEnDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"creadoPor"})
    Optional<Ticket> findWithCreadoPorById(Long id);

    @Query("SELECT t FROM Ticket t WHERE t.slaVenceEn < :ahora AND t.estado <> :estadoResuelto ORDER BY t.slaVenceEn ASC")
    List<Ticket> findVencidos(@Param("ahora") LocalDateTime ahora, @Param("estadoResuelto") EstadoTicket estadoResuelto);

    long countByEstado(EstadoTicket estado);
}
