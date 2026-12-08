package br.senai.reservas.repository;

import br.senai.reservas.entity.Reserva;
import br.senai.reservas.entity.StatusReserva;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findBySalaIdOrderByIdAsc(Long salaId);

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findByStatusOrderByIdAsc(StatusReserva status);

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findBySalaIdAndStatusOrderByIdAsc(Long salaId, StatusReserva status);

    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
            FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = :status
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
            """)
    boolean existeConflito(@Param("salaId") Long salaId,
                           @Param("status") StatusReserva status,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
            FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = :status
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
              AND r.id <> :reservaId
            """)
    boolean existeConflitoIgnorandoReserva(@Param("salaId") Long salaId,
                                           @Param("status") StatusReserva status,
                                           @Param("inicio") LocalDateTime inicio,
                                           @Param("fim") LocalDateTime fim,
                                           @Param("reservaId") Long reservaId);
}
