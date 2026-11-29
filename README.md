# TrabalhoGC
Repositório da disciplina de Gerência de Configuração da UFC.

Ferramenta de versionamento: git (com uso da interface do github).

Linguagens do projeto: Java, SQL.

Ferramenta de containerização e deploy: Docker.

Ferramenta de gerenciamento de banco de dados: postgreSQL e pgAdmin4.

## Observabilidade local

Pré-requisitos: Docker e Docker Compose.

```bash
cp .env.example .env
docker compose up -d --build
```

- API: http://localhost:8080
- Métricas: http://localhost:8080/metrics
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

Usuário/senha padrão do Grafana: `admin` / `admin`.

### Rotas simuladas

- `GET /saldo`: 10 a 50 ms, sem falhas.
- `GET /extrato`: 300 a 1200 ms, aproximadamente 10% de respostas 500.
- `POST /pix`: 100 a 1500 ms, aproximadamente 25% de respostas 500.
- `GET /metrics`: exposição Prometheus; não é contabilizada como tráfego.

Corpo opcional do PIX:

```bash
curl -H "Content-Type: application/json" -d '{"valor":25.50}' http://localhost:8080/pix
```

Para enviar um correlation ID próprio:

```bash
curl -H "X-Correlation-ID: teste-123" http://localhost:8080/saldo
```

Sem o header, a API gera um UUID e devolve-o no mesmo header da resposta.

### Logs

Os logs são JSON e são impressos no stdout do container:

```bash
docker compose logs -f app
```

Campos sensíveis conhecidos (CPF, documento, e-mail, telefone e senha) são mascarados.
Altere o nível com `LOG_LEVEL` no `.env`.

### Gerar carga

Linux/macOS/Git Bash:

```bash
chmod +x scripts/load-test.sh
DURATION=60 INTERVAL=0.5 ./scripts/load-test.sh
```

PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\load-test.ps1 -Duration 60 -Interval 0.5
```

### Simular vários usuários por 15 minutos

Linux/macOS/Git Bash:

```bash
chmod +x scripts/multi-user-load-test.sh
USERS=20 DURATION=900 INTERVAL=1 ./scripts/multi-user-load-test.sh
```

PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\multi-user-load-test.ps1 `
  -Users 20 -Duration 900 -Interval 1
```

`USERS` é o número de usuários simulados. `DURATION=900` significa 15 minutos.

### Grafana

O Prometheus já está configurado como data source. Os dashboards são criados manualmente.

1. Acesse http://localhost:3000 e entre com `admin` / `admin`.
2. Abra **Connections** > **Data sources**.
3. Confirme que existe o data source **Prometheus** apontando para `http://prometheus:9090`.
4. Clique em **Dashboards** > **New** > **New dashboard**.
5. Clique em **Add visualization** e selecione o data source **Prometheus**.
6. Use as queries abaixo em painéis separados.
7. Clique em **Run queries**, configure o título e o tipo do painel e depois em **Save dashboard**.

Queries sugeridas:

- Taxa de requisições sem séries inativas: `sum by (route) (rate(http_requests_total[1m])) > 0`
- Taxa de erros: `sum by (route) (rate(http_requests_total{status_code="500"}[1m]))`
- Latência P95 sem séries inativas: `histogram_quantile(0.95, sum by (le, route) (rate(http_request_duration_seconds_bucket[1m]))) > 0`
- Volume de PIX: `sum(pix_amount_reais_total)`