# ServiceHub

API back-end em **Java 21** e **Spring Boot 3.5** para gerenciamento de clientes, prestadores, catálogo de serviços e agendamentos, com persistência em **PostgreSQL 16**, migrações **Flyway**, autenticação **JWT**, consultas **REST + GraphQL**, documentação **OpenAPI/Swagger**, observabilidade com **Actuator + Prometheus + MDC (`X-Request-Id`)** e pipeline de **CI no GitHub Actions**.

## Sumário

- [Visão geral e arquitetura](#visão-geral-e-arquitetura)
- [Tecnologias](#tecnologias)
- [Endpoints principais](#endpoints-principais)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Como executar](#como-executar)
- [Testes e CI](#testes-e-ci)
- [Observabilidade](#observabilidade)
- [Decisões de arquitetura (ADRs)](#decisões-de-arquitetura-adrs)
- [Política de depreciação](#política-de-depreciação)
- [Limitações conhecidas](#limitações-conhecidas)

---

## Visão geral e arquitetura

```mermaid
flowchart LR
    U["Clientes / Frontend / Swagger / GraphiQL"] -- "HTTP + JSON / GraphQL (JWT Bearer)" --> API["ServiceHub API (Java 21 / Spring Boot 3.5)"]
    API -- "JDBC + Flyway" --> DB[("PostgreSQL 16 (volume postgres_data)")]
    P["Prometheus / Admin"] -- "GET /actuator/prometheus (ROLE_ADMIN)" --> API
```

A aplicação está organizada em camadas dentro de `src/main/java/com/servicehub/`:

- `controller/` — Controllers REST (`AuthController`, `ClientController`, `ProviderController`, `HelloController`) e GraphQL (`CatalogGraphQLController`).
- `service/` — Regras de negócio, verificação de conflitos (`409 Conflict`), autenticação e métricas (`AuthService`, `ClientService`, `ProviderService`, `CatalogService`).
- `repository/` — Repositórios Spring Data JPA (`UserRepository`, `ClientRepository`, `ProviderRepository`, `ServiceOfferingRepository`, `BookingRepository`).
- `model/` e `dto/` — Entidades JPA separadas dos contratos HTTP de entrada/saída (DTOs validados com Bean Validation).
- `security/` e `config/` — Filtro JWT stateless (`JwtAuthFilter`), inicialização segura do admin (`AdminInitializer`), CORS (`CorsConfig`), OpenAPI (`OpenApiConfig`) e correlação de logs (`RequestIdFilter`).
- `exception/` — Tratamento global de erros (`GlobalExceptionHandler` e `ErrorResponse`).

---

## Tecnologias

- **Java 21** & **Spring Boot 3.5.16**
- **Spring Web**, **Spring Data JPA**, **Spring Validation** e **Spring for GraphQL**
- **Spring Security** + **JWT (`jjwt 0.12.6`)** + **BCrypt**
- **PostgreSQL 16** + **Flyway** (`V1__Create_initial_schema.sql`, `V2__Add_query_indexes.sql`)
- **Springdoc OpenAPI 2.8.5** (Swagger UI)
- **Spring Boot Actuator** + **Micrometer Prometheus**
- **Docker** (multi-stage build) & **Docker Compose**
- **JUnit 5**, **Mockito**, **Spring MockMvc** & **GitHub Actions**

---

## Endpoints principais

### Públicos (sem token)

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/hello` | Verificação simples de disponibilidade |
| `GET` | `/api/status` | Status resumido em texto (`OK - v1.0`) |
| `GET` | `/api/info` | Status estruturado em JSON (`status`, `version`, `message`) |
| `POST` | `/api/auth/register` | Cadastro de usuário (`201 Created` + token JWT) |
| `POST` | `/api/auth/login` | Autenticação (`200 OK` + token JWT) |
| `GET` | `/actuator/health` | Saúde da aplicação para Docker e PaaS |
| `GET` | `/actuator/info` | Informações públicas do Actuator |
| `GET` | `/swagger-ui/index.html` | Documentação interativa OpenAPI (`/v3/api-docs`) |

### Protegidos (requerem `Authorization: Bearer <token>`)

| Método | Rota | Descrição |
|---|---|---|
| `GET` / `POST` | `/api/clients` | Lista clientes (`200`) / Cria cliente (`201` + `Location`, `409` se e-mail duplicado) |
| `GET` / `PUT` / `PATCH` / `DELETE` | `/api/clients/{id}` | Consulta, substitui, atualiza parcialmente ou remove cliente |
| `GET` / `POST` | `/api/providers` | Lista prestadores (`200`) / Cria prestador (`201` + `Location`, `409` se e-mail duplicado) |
| `GET` / `PUT` / `PATCH` / `DELETE` | `/api/providers/{id}` | Consulta, substitui, atualiza parcialmente ou remove prestador |
| `POST` | `/graphql` | Queries (`providers`, `provider`, `servicesByProvider`) e Mutations (`createService`, `bookService`) |
| `GET` | `/actuator/prometheus` | Métricas Micrometer/Prometheus (**somente `ROLE_ADMIN`**) |
| `GET` | `/actuator/metrics/**` | Métricas detalhadas do Actuator (**somente `ROLE_ADMIN`**) |

---

## Variáveis de ambiente

Copie [`.env.example`](.env.example) para `.env` (nunca versione `.env`) e preencha os valores:

| Variável | Descrição | Fallback local (`application.properties`) |
|---|---|---|
| `DB_NAME` | Nome do banco no Docker Compose | `servicehub` |
| `DB_URL` | URL JDBC do PostgreSQL (usada em PaaS/local) | `jdbc:postgresql://127.0.0.1:5433/servicehub` |
| `DB_USER` | Usuário do PostgreSQL | `servicehub` |
| `DB_PASS` | Senha do PostgreSQL | `servicehub` |
| `JWT_SECRET` | Segredo HMAC-SHA para assinar tokens (mín. 32 bytes) | Segredo apenas de dev |
| `ADMIN_EMAIL` | E-mail do administrador inicial | `admin@servicehub.com` |
| `ADMIN_PASSWORD` | Senha do administrador inicial | `Admin123` |
| `CORS_ALLOWED_ORIGINS` | Lista de origens permitidas separadas por vírgula | `http://localhost:*,http://127.0.0.1:*` |
| `SERVER_PORT` | Porta HTTP da API | `8080` |
| `SPRING_PROFILES_ACTIVE` | Perfil ativo (`prod` ativa logs JSON ECS e `ddl-auto=validate`) | Padrão (dev) |

---

## Como executar

### Opção 1 — Stack completa com Docker Compose (API + PostgreSQL)

1. Crie o arquivo `.env` a partir de `.env.example` e defina os valores.
2. Suba os containers:

```powershell
docker compose up -d --build
docker compose ps
```

3. Verifique a saúde da API:

```powershell
curl http://localhost:8080/api/info
curl http://localhost:8080/actuator/health
```

> **Importante:** Para parar os containers preservando os dados do banco no volume `postgres_data`, use apenas `docker compose down` (sem `-v`).

### Opção 2 — Execução local via Maven (com banco no Docker)

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

---

## Testes e CI

Para compilar e executar toda a suíte automatizada localmente:

```powershell
.\mvnw.cmd verify
```

O pipeline de Integração Contínua está configurado em [`.github/workflows/ci.yml`](.github/workflows/ci.yml) e executa `./mvnw -B verify` (Java 21 Temurin) e o build da imagem Docker (`servicehub-api:<commit-sha>`) a cada `push` ou `pull_request` na branch `main`.

---

## Observabilidade

- **Correlação de requisições (`X-Request-Id`):** `RequestIdFilter` valida o cabeçalho `X-Request-Id` (`^[A-Za-z0-9._-]{1,64}$`) ou gera um UUID, injeta `requestId` no MDC de todos os logs e devolve o cabeçalho na resposta HTTP.
- **Logs estruturados em produção:** Com `SPRING_PROFILES_ACTIVE=prod` ([`application-prod.properties`](src/main/resources/application-prod.properties)), os logs saem em JSON no formato ECS, com `requestId` em cada evento.
- **Métrica de negócio:** `CatalogService` registra o contador `servicehub.bookings.created` (exposto como `servicehub_bookings_created_total` em `/actuator/prometheus` para `ADMIN`), particionado pela tag de baixa cardinalidade `status`.

---

## Decisões de arquitetura (ADRs)

As decisões arquiteturais do projeto estão registradas em [`docs/adr/`](docs/adr/) e a autoavaliação completa encontra-se em [`docs/diagnostico.md`](docs/diagnostico.md):

- [ADR-0001 — Stack e versões do ServiceHub](docs/adr/0001-stack-e-versoes.md)
- [ADR-0002 — Autenticação stateless com JWT e admin por variável de ambiente](docs/adr/0002-autenticacao-jwt-stateless.md)
- [ADR-0003 — Observabilidade, rastreio por X-Request-Id e critérios de breaking change](docs/adr/0003-observabilidade-e-governanca.md)

---

## Política de depreciação

Quando uma mudança incompatível (*breaking change*) exigir uma nova versão de rota ou contrato, o ServiceHub segue quatro etapas:

1. **Anunciar:** registrar a depreciação no changelog, na documentação OpenAPI (`deprecated: true`) e no aviso aos consumidores, informando a data de desligamento.
2. **Conviver:** manter a versão antiga e a nova em paralelo durante um prazo mínimo de **90 dias** para migração.
3. **Avisar nas respostas HTTP:** incluir os cabeçalhos padrão RFC 9745 e RFC 8594 nas rotas depreciadas:
   - `Deprecation: @<unix-timestamp>` (data de início da depreciação);
   - `Sunset: <HTTP-date>` (data prevista de desligamento);
   - `Link: <url-guia-migracao>; rel="deprecation"`.
4. **Desligar:** após o prazo de `Sunset`, a rota antiga passa a responder `410 Gone` com referência para o guia de migração.

---

## Limitações conhecidas

| Limitação | Por que ficou assim | Impacto | Como resolveríamos |
|---|---|---|---|
| **Sem limite de taxa (Rate Limiting)** | Escopo focado nos módulos centrais sem API Gateway externo | `/api/auth/login` fica sujeito a tentativas repetidas | Filtro com Bucket4j ou API Gateway respondendo `429 Too Many Requests` |
| **Exclusão física em `DELETE`** | Modelagem inicial direta para CRUD | Exclusão de registro com vínculo ativo retorna `409 Conflict` | Exclusão lógica (`active = false`) e filtro nas consultas |
| **Busca textual com `LIKE '%termo%'`** | Atende volumes pequenos e médios sem extensões extras | Não usa índice B-tree por ter curinga à esquerda | Extensão `pg_trgm` com índice GIN em `provider(service)` |
| **Perfil `test` com banco em memória** | Permite rodar testes sem depender de Docker ativo localmente | Não exercita recursos exclusivos do PostgreSQL no perfil `test` | Testcontainers (`postgresql:16`) com `@ServiceConnection` |
| **Headers `Deprecation`/`Sunset` ainda inativos** | Só existe a primeira versão pública da API | Nenhum impacto atual | Filtro/interceptor nas rotas legadas quando surgir uma `v2` |
