package br.senai.reservas.dto;

import br.senai.reservas.entity.Sala;

public record SalaResponse(
        Long id,
        String nome,
        String localizacao,
        Integer capacidade,
        Boolean ativa
) {
    public static SalaResponse de(Sala sala) {
        return new SalaResponse(
                sala.getId(),
                sala.getNome(),
                sala.getLocalizacao(),
                sala.getCapacidade(),
                sala.getAtiva()
        );
    }
}
