# AI Menu Widget — Spring Boot Backend

## Run
```bash
mvn spring-boot:run
```
Server runs on `http://localhost:8080`.

## Endpoint
`POST /api/generate-item-details`

Body:
```json
{ "itemName": "Paneer Tikka Pizza", "model": "gpt-4" }
```
Headers (optional): `X-Client-Id: your-client-id`

## Notes
- Basic validation and in-memory rate limiting.
- LLM is simulated for offline use; plug in real provider inside `LLMService`.
