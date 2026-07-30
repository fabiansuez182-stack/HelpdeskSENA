package com.helpdesk.entity;

import com.helpdesk.enums.EstadoTicket;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cambios_estado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CambioEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTicket estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTicket estadoNuevo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cambiado_por_id", nullable = false)
    private Usuario cambiadoPor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime cambiadoEn;

    @PrePersist
    protected void onCreate() {
        if (this.cambiadoEn == null) {
            this.cambiadoEn = LocalDateTime.now();
        }
    }

    @Column(columnDefinition = "TEXT")
    private String comentario;
}
