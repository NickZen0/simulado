#!/usr/bin/env bash
BASE="${BASE:-http://localhost:8080}"
AUTH="avaliador:senai123"
OK=0; FALHA=0

testar() {
  local nome="$1" metodo="$2" rota="$3" esperado="$4" auth="$5" corpo="$6"
  local args=(-s -o /tmp/resp.json -w "%{http_code}" -X "$metodo" "$BASE$rota")
  [ -n "$auth" ] && args+=(-u "$auth")
  [ -n "$corpo" ] && args+=(-H "Content-Type: application/json" --data-raw "$corpo")
  local codigo
  codigo=$(curl "${args[@]}")
  if [ "$codigo" = "$esperado" ]; then
    echo "[OK]    $codigo  $metodo $rota  - $nome"; OK=$((OK+1))
  else
    echo "[FALHA] $codigo (esperado $esperado)  $metodo $rota  - $nome"; cat /tmp/resp.json; echo; FALHA=$((FALHA+1))
  fi
}

testar 'Status sem autenticação' GET '/status' 200 "" ''
testar 'Salas sem autenticação' GET '/salas' 401 "" ''
testar 'Salas com senha errada' GET '/salas' 401 "avaliador:errada" ''
testar 'Listar salas vazio' GET '/salas' 200 "$AUTH" ''
testar 'Cadastrar sala 1' POST '/salas' 201 "$AUTH" '{"nome": "Sala de Reuniões 1", "localizacao": "Bloco A - Segundo andar", "capacidade": 12, "ativa": true}'
testar 'Cadastrar sala 2' POST '/salas' 201 "$AUTH" '{"nome": "Auditório Principal", "localizacao": "Bloco B - Térreo", "capacidade": 80, "ativa": true}'
testar 'Cadastrar sala 3 inativa' POST '/salas' 201 "$AUTH" '{"nome": "Laboratório de Informática", "localizacao": "Bloco C", "capacidade": 30, "ativa": false}'
testar 'Cadastrar sala inválida' POST '/salas' 400 "$AUTH" '{"nome": "", "localizacao": "", "capacidade": 0, "ativa": true}'
testar 'Listar salas' GET '/salas' 200 "$AUTH" ''
testar 'Buscar sala 1' GET '/salas/1' 200 "$AUTH" ''
testar 'Buscar sala inexistente' GET '/salas/999' 404 "$AUTH" ''
testar 'Buscar sala id inválido' GET '/salas/abc' 400 "$AUTH" ''
testar 'Cadastrar reserva válida' POST '/reservas' 201 "$AUTH" '{"responsavel": "Maria da Silva", "emailResponsavel": "maria.silva@email.com", "quantidadeParticipantes": 10, "dataHoraInicio": "2026-12-10T14:00:00", "dataHoraFim": "2026-12-10T16:00:00", "finalidade": "Reunião de planejamento", "salaId": 1}'
testar 'Conflito 13-15' POST '/reservas' 409 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T13:00:00", "dataHoraFim": "2026-12-10T15:00:00", "finalidade": "Teste", "salaId": 1}'
testar 'Conflito 14:30-15:30' POST '/reservas' 409 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T14:30:00", "dataHoraFim": "2026-12-10T15:30:00", "finalidade": "Teste", "salaId": 1}'
testar 'Conflito 15-17' POST '/reservas' 409 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T15:00:00", "dataHoraFim": "2026-12-10T17:00:00", "finalidade": "Teste", "salaId": 1}'
testar 'Conflito 14-16' POST '/reservas' 409 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T14:00:00", "dataHoraFim": "2026-12-10T16:00:00", "finalidade": "Teste", "salaId": 1}'
testar 'Sem conflito 12-14' POST '/reservas' 201 "$AUTH" '{"responsavel": "Ana", "emailResponsavel": "ana@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T12:00:00", "dataHoraFim": "2026-12-10T14:00:00", "finalidade": "Antes", "salaId": 1}'
testar 'Sem conflito 16-18' POST '/reservas' 201 "$AUTH" '{"responsavel": "Pedro", "emailResponsavel": "pedro@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-10T16:00:00", "dataHoraFim": "2026-12-10T18:00:00", "finalidade": "Depois", "salaId": 1}'
testar 'Capacidade excedida' POST '/reservas' 422 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 13, "dataHoraInicio": "2026-12-11T09:00:00", "dataHoraFim": "2026-12-11T10:00:00", "finalidade": "Teste", "salaId": 1}'
testar 'Sala inativa' POST '/reservas' 422 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-11T09:00:00", "dataHoraFim": "2026-12-11T10:00:00", "finalidade": "Teste", "salaId": 3}'
testar 'Sala inexistente' POST '/reservas' 404 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-11T09:00:00", "dataHoraFim": "2026-12-11T10:00:00", "finalidade": "Teste", "salaId": 999}'
testar 'Período inválido' POST '/reservas' 400 "$AUTH" '{"responsavel": "João", "emailResponsavel": "joao@email.com", "quantidadeParticipantes": 5, "dataHoraInicio": "2026-12-11T10:00:00", "dataHoraFim": "2026-12-11T09:00:00", "finalidade": "Teste", "salaId": 1}'
testar 'Dados obrigatórios ausentes' POST '/reservas' 400 "$AUTH" '{"responsavel": "", "emailResponsavel": "email-invalido", "quantidadeParticipantes": 0}'
testar 'JSON malformado' POST '/reservas' 400 "$AUTH" '{ "responsavel": '
testar 'Listar todas as reservas' GET '/reservas' 200 "$AUTH" ''
testar 'Filtrar por sala' GET '/reservas?salaId=1' 200 "$AUTH" ''
testar 'Filtrar por status' GET '/reservas?status=AGENDADA' 200 "$AUTH" ''
testar 'Filtrar por sala e status' GET '/reservas?salaId=1&status=AGENDADA' 200 "$AUTH" ''
testar 'Filtrar sem resultados' GET '/reservas?salaId=2' 200 "$AUTH" ''
testar 'Filtrar status inválido' GET '/reservas?status=XYZ' 400 "$AUTH" ''
testar 'Buscar reserva 1' GET '/reservas/1' 200 "$AUTH" ''
testar 'Buscar reserva inexistente' GET '/reservas/999' 404 "$AUTH" ''
testar 'Atualizar reserva 1 mesmo horário (não conflita consigo)' PUT '/reservas/1' 200 "$AUTH" '{"responsavel": "Maria da Silva", "emailResponsavel": "maria.silva@email.com", "quantidadeParticipantes": 8, "dataHoraInicio": "2026-12-10T14:00:00", "dataHoraFim": "2026-12-10T16:00:00", "finalidade": "Reunião ajustada", "salaId": 1}'
testar 'Atualizar reserva 1 conflitando com outra' PUT '/reservas/1' 409 "$AUTH" '{"responsavel": "Maria da Silva", "emailResponsavel": "maria.silva@email.com", "quantidadeParticipantes": 8, "dataHoraInicio": "2026-12-10T13:00:00", "dataHoraFim": "2026-12-10T15:00:00", "finalidade": "Conflito", "salaId": 1}'
testar 'Atualizar reserva 1 para sala 2 (exemplo do enunciado)' PUT '/reservas/1' 200 "$AUTH" '{"responsavel": "Maria da Silva", "emailResponsavel": "maria.silva@email.com", "quantidadeParticipantes": 8, "dataHoraInicio": "2026-12-10T15:00:00", "dataHoraFim": "2026-12-10T17:00:00", "finalidade": "Reunião de acompanhamento", "salaId": 2}'
testar 'Atualizar reserva inexistente' PUT '/reservas/999' 404 "$AUTH" '{"responsavel": "Maria da Silva", "emailResponsavel": "maria.silva@email.com", "quantidadeParticipantes": 8, "dataHoraInicio": "2026-12-10T15:00:00", "dataHoraFim": "2026-12-10T17:00:00", "finalidade": "X", "salaId": 2}'
testar 'Cancelar reserva 1' PATCH '/reservas/1/cancelamento' 200 "$AUTH" ''
testar 'Cancelar reserva 1 de novo' PATCH '/reservas/1/cancelamento' 409 "$AUTH" ''
testar 'Cancelar reserva inexistente' PATCH '/reservas/999/cancelamento' 404 "$AUTH" ''
testar 'Nova reserva no horário da cancelada (sala 2)' POST '/reservas' 201 "$AUTH" '{"responsavel": "Carlos", "emailResponsavel": "carlos@email.com", "quantidadeParticipantes": 20, "dataHoraInicio": "2026-12-10T15:00:00", "dataHoraFim": "2026-12-10T17:00:00", "finalidade": "Reaproveitando horário", "salaId": 2}'
testar 'Filtrar canceladas' GET '/reservas?status=CANCELADA' 200 "$AUTH" ''
testar 'Método não permitido' DELETE '/salas/1' 405 "$AUTH" ''

echo
echo "Resultado: $OK OK, $FALHA falhas"
