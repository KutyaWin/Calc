# Project notes for coding agents

## Verification

Run these before considering backend/frontend changes complete:

```bash
./mvnw clean verify
node --check src/main/resources/static/app.js
```

Useful smoke check after packaging:

```bash
java -jar target/roman-calculator-1.0.0.jar
curl -X POST http://localhost:8888/api/calculate \
  -H 'Content-Type: application/json' \
  -d '{"num1":"XIV","operation":"+","num2":"V"}'
curl 'http://localhost:8888/calculate?num1=10&op=-'
```

The second curl intentionally checks legacy behavior and must return `Ошибка: Неверные параметры запроса` as plain text with HTTP 200.

## Project constraints

- Do not add author names to README, UI, docs, or new project metadata unless the user explicitly asks; the user requested their removal during the teacher-facing polish.
- Preserve the legacy `GET /calculate` plain-text contract for old clients. Modern JSON API errors may use HTTP 400, but legacy calculation errors and missing/blank parameters stay HTTP 200 plain text.
- LCD1602 pin values in code and documentation are WiringPi numbers, not BCM GPIO or physical header pin numbers. Keep all three numbering systems distinct in hardware docs.
- `android-client/` is a historical prototype, not part of the Maven build or current demo path.
- Prefer small dependency-free frontend changes; the web UI is plain HTML/CSS/JavaScript served by Spring Boot.

See `docs/solutions/` for the context behind durable decisions.
