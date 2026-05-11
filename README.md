# External Ledger (Mock System B)

This service simulates the behavior of System B for the Saga Gateway assessment.

## Responsibilities
- Accepts events from the Gateway over WebSocket
- Responds with SUCCESS or FAILED based on internal rules
- Returns ERR_BUSY for ~5% of messages to trigger Gateway retries
- Randomly drops WebSocket connections to test Gateway reconnect logic
- Sends ACK payloads back to the Gateway:
  {
  "transactionId": "...",
  "status": "SUCCESS | FAILED"
  }

## Running
The service runs automatically via docker-compose:
docker compose up

## WebSocket Endpoint
ws://external-ledger:6002/mock-ws

## Behavior Summary
- 95% of messages → SUCCESS
- 5% of messages → ERR_BUSY
- Occasional WS disconnects → forces Gateway to reconnect
- Stateless mock; no persistence required
