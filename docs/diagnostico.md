# Diagnóstico Final e Auditoria — ServiceHub

Data da auditoria: `2026-12-08`

Este documento consolida a autoavaliação técnica do repositório **ServiceHub** frente à rubrica de qualidade da disciplina (Consistência, Segurança, Documentação, Testabilidade e Operabilidade), com evidências diretas no código-fonte e declaração transparente das limitações e dívidas técnicas.

---

## 1. Rubrica de Qualidade da API (com evidências)

| Critério | Status | Evidências no repositório |
|---|---|---|
| **Consistência** | Atendido com evidência | DTOs dedicados de entrada/saída (`src/main/java/com/servicehub/dto/`), `201 Created` com cabeçalho `Location` em `ClientController` e `ProviderController`, `204 No Content` em `DELETE`, `409 Conflict` para e-mail duplicado e tratamento global padronizado em `GlobalExceptionHandler` (`ErrorResponse`). |
| **Segurança** | Atendido com evidência | Autenticação stateless via JWT (`SecurityConfig`, `JwtAuthFilter`, `JwtService`), hash BCrypt (`PasswordEncoder`), `401 Unauthorized` sem token, `/actuator/**` restrito a `ROLE_ADMIN` (exceto `health`/`info`), sanitização contra XSS (`InputSanitizer`), CORS configurável via `CORS_ALLOWED_ORIGINS` (`CorsConfig`) e ocultação de stacktrace (`server.error.include-*=never`). |
| **Documentação** | Atendido com evidência | Contrato OpenAPI 3 / Swagger UI configurado em `OpenApiConfig` e anotações `@Tag`, `@Operation`, `@ApiResponses` e `@Schema` nos controllers e DTOs; `README.md` atualizado, `.env.example` sem segredos e 3 ADRs em `docs/adr/`. |
| **Testabilidade** | Atendido com evidência | Testes unitários e de camada web/integração em `src/test/java/com/servicehub/` (`ClientServiceTest`, `ClientServiceEmailConflictTest`, `ProviderServiceTest`, `ClientControllerTest`, `ProviderControllerTest`, `ServiceHubIntegrationTest`, `ObservabilityTest`). |
| **Operabilidade** | Atendido com evidência | `Dockerfile` multi-stage (Java 21), `docker-compose.yml` com PostgreSQL 16, volume persistente `postgres_data`, `healthcheck` (`pg_isready`) + `condition: service_healthy`, `restart: unless-stopped`, rastreio por `X-Request-Id` no MDC (`RequestIdFilter`), logs JSON ECS no perfil `prod` (`application-prod.properties`), métrica Micrometer/Prometheus (`servicehub.bookings.created`) e pipeline CI em `.github/workflows/ci.yml`. |

---

## 2. Checklist dos Quatro Grupos de Critérios

### Funcionamento
- [x] `docker-compose.yml` sobe PostgreSQL 16 e a API sem passos manuais extras (após configurar `.env` a partir de `.env.example`).
- [x] Persistência garantida por volume nomeado (`postgres_data:/var/lib/postgresql/data`).
- [x] CORS habilitado para origens explícitas via variável `CORS_ALLOWED_ORIGINS` (incluindo `http://localhost:5173`), expondo `Location` e `X-Request-Id`.
- [x] Endpoints de saúde e verificação pública operacionais (`/api/status`, `/api/info`, `/actuator/health`).

### Banco de Dados
- [x] Migrações versionadas com Flyway em `src/main/resources/db/migration/`:
  - `V1__Create_initial_schema.sql`: tabelas `users`, `client`, `provider`, `service_offering` e `booking`, constraints e índices de FKs.
  - `V2__Add_query_indexes.sql`: índices B-tree para buscas de unicidade de e-mail em `client(email)` e `provider(email)` (sem editar a `V1`).
- [x] Perfil `prod` configurado com `spring.jpa.hibernate.ddl-auto=validate` e `spring.jpa.show-sql=false`.

### Qualidade e Segurança
- [x] Rotas protegidas exigem JWT válido e respondem `401` sem token (`ServiceHubIntegrationTest`, `ObservabilityTest`).
- [x] Conflito de regra de negócio (e-mail já cadastrado em `POST`/`PUT`/`PATCH`) retorna `409 Conflict` (`ClientServiceEmailConflictTest`).
- [x] Pipeline GitHub Actions (`.github/workflows/ci.yml`) configurado com `actions/checkout@v5`, `actions/setup-java@v5` (Temurin 21), `./mvnw -B verify` e build da imagem Docker com tag `${{ github.sha }}`.

### Processo e Governança
- [x] `.env` listado no `.gitignore` e `.env.example` versionado sem segredos.
- [x] Três decisões arquiteturais registradas no formato Michael Nygard em `docs/adr/`:
  - `0001-stack-e-versoes.md`
  - `0002-autenticacao-jwt-stateless.md`
  - `0003-observabilidade-e-governanca.md`
- [x] Política de depreciação documentada no `README.md` (RFC 9745 `Deprecation`, RFC 8594 `Sunset`, `Link` e `410 Gone`).

---

## 3. Notas de Modelagem e Limitações Declaradas

> **Nota sobre o contrato atual do projeto:** Este repositório implementa os fluxos REST em `/api/auth`, `/api/clients`, `/api/providers` e `/api/info` (porta padrão `8080`, sobrescritível via `SERVER_PORT`), além do catálogo de serviços e agendamentos (`ServiceOffering` e `Booking`) via GraphQL (`/graphql`). Caso seja utilizada uma bancada externa que espere prefixo `/api/v1`, porta `8090` ou `application/problem+json` (RFC 9457), basta ajustar `SERVER_PORT=8090` e alinhar o adaptador de rotas.

| Limitação | Por que ficou assim | Impacto | Como resolveríamos |
|---|---|---|---|
| **Sem limite de taxa (Rate Limiting)** | Escopo focado nos módulos centrais da disciplina sem API Gateway externo | Endpoint `/api/auth/login` fica sujeito a tentativas repetidas de força bruta | Adicionar rate limiting por IP/cliente via Bucket4j em filtro HTTP ou em um API Gateway respondendo `429 Too Many Requests` |
| **Exclusão física em `DELETE`** | Modelagem inicial direta para CRUD de `Client` e `Provider` | Remover um cliente ou prestador vinculado a `service_offering`/`booking` gera conflito de FK (`409 Conflict`) | Adotar exclusão lógica com coluna `active BOOLEAN DEFAULT TRUE` e filtrar registros ativos nas consultas |
| **Busca textual com `LIKE '%termo%'`** | `findByServiceContainingIgnoreCase` atende bem volumes pequenos e médios | Não utiliza índice B-tree devido ao curinga à esquerda e `LOWER()` | Habilitar extensão `pg_trgm` no PostgreSQL com índice GIN sobre `provider(service)` em cenários de alto volume |
| **Testes com H2 no perfil `test`** | Permite rodar a suíte localmente mesmo sem Docker ativo na máquina | Não valida sintaxe exclusiva do PostgreSQL durante `@ActiveProfiles("test")` | Migrar os testes de integração para Testcontainers (`postgresql:16`) com `@ServiceConnection` no CI |
| **Sem emissão ativa de headers `Deprecation`/`Sunset`** | A API está em sua primeira versão pública, sem rotas depreciadas no momento | Nenhum impacto atual; necessário apenas quando surgir uma v2 incompatível | Criar interceptor/filtro para rotas legadas injetando `Deprecation`, `Sunset` e `Link` conforme política do `README.md` |
