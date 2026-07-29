package com.helpdesk.dto;

import com.helpdesk.enums.EstadoTicket;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CambioEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoTicket estado;

    private String comentario;
}
