package br.senai.reservas.dto;

import br.senai.reservas.entity.Sala;

public record SalaResumoResponse(
        Long id,
        String nome,
        String localizacao
) {
    public static SalaResumoResponse de(Sala sala) {
        return new SalaResumoResponse(sala.getId(), sala.getNome(), sala.getLocalizacao());
    }
}
