package br.senai.reservas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ReservaRequest(
        @NotBlank(message = "O nome do responsável é obrigatório")
        @Size(max = 100, message = "O nome do responsável deve ter no máximo 100 caracteres")
        String responsavel,

        @NotBlank(message = "O e-mail do responsável é obrigatório")
        @Email(message = "O e-mail do responsável deve ter um formato válido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String emailResponsavel,

        @NotNull(message = "A quantidade de participantes é obrigatória")
        @Positive(message = "A quantidade de participantes deve ser maior que zero")
        Integer quantidadeParticipantes,

        @NotNull(message = "A data e hora de início são obrigatórias")
        LocalDateTime dataHoraInicio,

        @NotNull(message = "A data e hora de término são obrigatórias")
        LocalDateTime dataHoraFim,

        @NotBlank(message = "A finalidade é obrigatória")
        @Size(max = 255, message = "A finalidade deve ter no máximo 255 caracteres")
        String finalidade,

        @NotNull(message = "A sala é obrigatória")
        Long salaId
) {
}
