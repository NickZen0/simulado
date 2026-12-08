package br.senai.reservas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SalaRequest(
        @NotBlank(message = "O nome da sala é obrigatório")
        @Size(max = 100, message = "O nome da sala deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "A localização da sala é obrigatória")
        @Size(max = 150, message = "A localização deve ter no máximo 150 caracteres")
        String localizacao,

        @NotNull(message = "A capacidade é obrigatória")
        @Positive(message = "A capacidade deve ser maior que zero")
        Integer capacidade,

        Boolean ativa
) {
}
