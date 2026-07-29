package com.helpdesk.repository;

import com.helpdesk.entity.CambioEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CambioEstadoRepository extends JpaRepository<CambioEstado, Long> {

    List<CambioEstado> findByTicketIdOrderByCambiadoEnDesc(Long ticketId);
}
