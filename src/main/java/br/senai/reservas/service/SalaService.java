package br.senai.reservas.service;

import br.senai.reservas.dto.SalaRequest;
import br.senai.reservas.dto.SalaResponse;
import br.senai.reservas.entity.Sala;
import br.senai.reservas.exception.RecursoNaoEncontradoException;
import br.senai.reservas.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    @Transactional
    public SalaResponse cadastrar(SalaRequest request) {
        Boolean ativa = request.ativa() == null ? Boolean.TRUE : request.ativa();
        Sala sala = new Sala(request.nome().trim(), request.localizacao().trim(), request.capacidade(), ativa);
        return SalaResponse.de(salaRepository.save(sala));
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> listar() {
        return salaRepository.findAllByOrderByIdAsc()
                .stream()
                .map(SalaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaResponse buscarPorId(Long id) {
        return SalaResponse.de(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Sala buscarEntidade(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada com o id " + id));
    }
}
