package com.helpdesk.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadisticasResponse {

    private Map<String, Long> ticketsPorEstado;
    private long totalTickets;
    private long ticketsVencidos;
    private double porcentajeCumplimientoSla;
}
