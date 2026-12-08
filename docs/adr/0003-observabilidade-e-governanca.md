# ADR-0003 — Observabilidade, rastreio por X-Request-Id e critérios de breaking change

- **Status:** Aceito
- **Data:** 2026-12-08

## Contexto

Com a API pronta para rodar em ambiente gerenciado (PaaS), é necessário diagnosticar falhas sem reproduzi-las localmente, expor saúde e métricas de negócio sem vazar informações sensíveis e definir regras claras de evolução do contrato.

## Decisão

1. Expor `/actuator/health` e `/actuator/info` publicamente (com detalhes restritos a `ADMIN`) e restringir `/actuator/metrics` e `/actuator/prometheus` à role `ADMIN`.
2. Correlacionar logs com o cabeçalho `X-Request-Id` validado por `RequestIdFilter` (`^[A-Za-z0-9._-]{1,64}$`), propagado no MDC e devolvido na resposta; habilitar logs estruturados em JSON (ECS) no perfil `prod`.
3. Tratar como **breaking change** qualquer remoção/renomeação de campo, alteração de tipo, novo campo obrigatório na entrada ou mudança de status HTTP; mudanças compatíveis evoluem na versão atual e mudanças incompatíveis exigem nova versão acompanhada de política de depreciação.

## Consequências

- **Positivas:** Rastreabilidade ponta a ponta de requisições, métricas de negócio (`servicehub.bookings.created`) prontas para Prometheus/Grafana e previsibilidade para consumidores da API.
- **Negativas / Custos:** Pequeno overhead de filtro HTTP e disciplina obrigatória de nunca usar tags de alta cardinalidade (como IDs de usuário) em métricas nem registrar segredos em logs.
