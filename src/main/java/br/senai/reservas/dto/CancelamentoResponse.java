package br.senai.reservas.dto;

import br.senai.reservas.entity.Reserva;
import br.senai.reservas.entity.StatusReserva;

public record CancelamentoResponse(
        Long id,
        String responsavel,
        StatusReserva status
) {
    public static CancelamentoResponse de(Reserva reserva) {
        return new CancelamentoResponse(reserva.getId(), reserva.getResponsavel(), reserva.getStatus());
    }
}
