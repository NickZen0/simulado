package br.senai.reservas.service;

import br.senai.reservas.dto.CancelamentoResponse;
import br.senai.reservas.dto.ReservaRequest;
import br.senai.reservas.dto.ReservaResponse;
import br.senai.reservas.entity.Reserva;
import br.senai.reservas.entity.Sala;
import br.senai.reservas.entity.StatusReserva;
import br.senai.reservas.exception.ConflitoException;
import br.senai.reservas.exception.RecursoNaoEncontradoException;
import br.senai.reservas.exception.RegraNegocioException;
import br.senai.reservas.exception.RequisicaoInvalidaException;
import br.senai.reservas.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaService salaService;

    public ReservaService(ReservaRepository reservaRepository, SalaService salaService) {
        this.reservaRepository = reservaRepository;
        this.salaService = salaService;
    }

    @Transactional
    public ReservaResponse cadastrar(ReservaRequest request) {
        validarPeriodo(request.dataHoraInicio(), request.dataHoraFim());
        Sala sala = buscarSalaDisponivel(request.salaId());
        validarCapacidade(sala, request.quantidadeParticipantes());

        boolean conflito = reservaRepository.existeConflito(
                sala.getId(),
                StatusReserva.AGENDADA,
                request.dataHoraInicio(),
                request.dataHoraFim()
        );
        if (conflito) {
            throw new ConflitoException("Já existe uma reserva agendada para esta sala no período informado");
        }

        Reserva reserva = new Reserva();
        preencherDados(reserva, request, sala);
        reserva.setStatus(StatusReserva.AGENDADA);

        return ReservaResponse.de(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(Long salaId, StatusReserva status) {
        List<Reserva> reservas;

        if (salaId != null && status != null) {
            reservas = reservaRepository.findBySalaIdAndStatusOrderByIdAsc(salaId, status);
        } else if (salaId != null) {
            reservas = reservaRepository.findBySalaIdOrderByIdAsc(salaId);
        } else if (status != null) {
            reservas = reservaRepository.findByStatusOrderByIdAsc(status);
        } else {
            reservas = reservaRepository.findAllByOrderByIdAsc();
        }

        return reservas.stream()
                .map(ReservaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscarPorId(Long id) {
        return ReservaResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ReservaResponse atualizar(Long id, ReservaRequest request) {
        Reserva reserva = buscarEntidade(id);

        validarPeriodo(request.dataHoraInicio(), request.dataHoraFim());
        Sala sala = buscarSalaDisponivel(request.salaId());
        validarCapacidade(sala, request.quantidadeParticipantes());

        if (reserva.getStatus() == StatusReserva.AGENDADA) {
            boolean conflito = reservaRepository.existeConflitoIgnorandoReserva(
                    sala.getId(),
                    StatusReserva.AGENDADA,
                    request.dataHoraInicio(),
                    request.dataHoraFim(),
                    reserva.getId()
            );
            if (conflito) {
                throw new ConflitoException("Já existe outra reserva agendada para esta sala no período informado");
            }
        }

        preencherDados(reserva, request, sala);

        return ReservaResponse.de(reservaRepository.save(reserva));
    }

    @Transactional
    public CancelamentoResponse cancelar(Long id) {
        Reserva reserva = buscarEntidade(id);

        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ConflitoException("A reserva já está cancelada");
        }
        if (reserva.getStatus() == StatusReserva.CONCLUIDA) {
            throw new ConflitoException("Uma reserva concluída não pode ser cancelada");
        }

        reserva.setStatus(StatusReserva.CANCELADA);

        return CancelamentoResponse.de(reservaRepository.save(reserva));
    }

    private Reserva buscarEntidade(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada com o id " + id));
    }

    private Sala buscarSalaDisponivel(Long salaId) {
        Sala sala = salaService.buscarEntidade(salaId);
        if (!Boolean.TRUE.equals(sala.getAtiva())) {
            throw new RegraNegocioException("A sala informada está inativa e não aceita novas reservas");
        }
        return sala;
    }

    private void validarCapacidade(Sala sala, Integer quantidadeParticipantes) {
        if (quantidadeParticipantes > sala.getCapacidade()) {
            throw new RegraNegocioException(
                    "A quantidade de participantes (" + quantidadeParticipantes
                            + ") ultrapassa a capacidade da sala (" + sala.getCapacidade() + ")"
            );
        }
    }

    private void validarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (!inicio.isBefore(fim)) {
            throw new RequisicaoInvalidaException("A data e hora de início devem ser anteriores à data e hora de término");
        }
    }

    private void preencherDados(Reserva reserva, ReservaRequest request, Sala sala) {
        reserva.setResponsavel(request.responsavel().trim());
        reserva.setEmailResponsavel(request.emailResponsavel().trim());
        reserva.setQuantidadeParticipantes(request.quantidadeParticipantes());
        reserva.setDataHoraInicio(request.dataHoraInicio());
        reserva.setDataHoraFim(request.dataHoraFim());
        reserva.setFinalidade(request.finalidade().trim());
        reserva.setSala(sala);
    }
}
