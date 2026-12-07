# Contrato: portaria e visitas

## Listar alertas

`GET /v1/gatehouse/alerts?limit=50`

Exige Bearer token de usuário `CONCIERGE`, `PORTEIRO` ou `ADMIN`. O tenant é
obtido do token; nenhum `tenantId` enviado pelo cliente altera o escopo.

```json
{
  "data": [
    {
      "id": "uuid",
      "invitationId": "uuid",
      "visitorName": "Carlos Mendes",
      "visitorType": "Prestador",
      "authorizationMode": "preauthorized",
      "apartment": "302",
      "block": "A",
      "arrivedAt": "2026-12-04T20:10:00",
      "invitationStatus": "validated",
      "status": "waiting",
      "attendedAt": null
    }
  ]
}
```

As validações do QR Code criam uma visita com status `waiting`, inclusive
quando a autorização do morador ainda está pendente. A listagem retorna as
visitas mais recentes para compor o histórico da portaria.

## Atender alerta

`POST /v1/gatehouse/alerts/attend`

```json
{
  "alertId": "uuid"
}
```

O atendimento é transacional, registra o `personId` do porteiro e o horário,
altera a visita para `attended` e finaliza o convite como `validated`. Uma
segunda tentativa de atendimento retorna `409 Conflict`.

## Registro síncrono

Enquanto o SQS não estiver provisionado, o registro da visita ocorre dentro da
mesma transação PostgreSQL da validação do convite. O campo `validationId` é
único e torna reenvios idempotentes.
