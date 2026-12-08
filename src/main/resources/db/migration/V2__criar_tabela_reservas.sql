CREATE TABLE reservas (
    id BIGSERIAL PRIMARY KEY,
    responsavel VARCHAR(100) NOT NULL,
    email_responsavel VARCHAR(150) NOT NULL,
    quantidade_participantes INTEGER NOT NULL,
    data_hora_inicio TIMESTAMP NOT NULL,
    data_hora_fim TIMESTAMP NOT NULL,
    finalidade VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    sala_id BIGINT NOT NULL,
    CONSTRAINT fk_reservas_sala FOREIGN KEY (sala_id) REFERENCES salas (id),
    CONSTRAINT ck_reservas_participantes CHECK (quantidade_participantes > 0),
    CONSTRAINT ck_reservas_periodo CHECK (data_hora_inicio < data_hora_fim),
    CONSTRAINT ck_reservas_status CHECK (status IN ('AGENDADA', 'CANCELADA', 'CONCLUIDA'))
);

CREATE INDEX idx_reservas_sala_id ON reservas (sala_id);
CREATE INDEX idx_reservas_status ON reservas (status);
