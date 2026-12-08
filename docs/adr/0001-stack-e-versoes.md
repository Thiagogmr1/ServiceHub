# ADR-0001 — Stack e versões do ServiceHub

- **Status:** Aceito
- **Data:** 2026-12-08

## Contexto

O ServiceHub precisava de uma base tecnológica estável, produtiva e com amplo suporte da comunidade para desenvolver uma API REST e GraphQL com persistência relacional e empacotamento em container.

## Decisão

Fixamos Java 21 (LTS), Spring Boot 3.5.16, PostgreSQL 16 e Flyway para migrações versionadas de schema, empacotados em uma imagem Docker multi-stage com `eclipse-temurin:21`.

## Consequências

- **Positivas:** Suporte de longo prazo do Java 21, ecossistema maduro do Spring (Security, Data JPA, GraphQL, Actuator) e histórico reproduzível de banco com Flyway.
- **Negativas / Custos:** Exige manter a compatibilidade entre versões do Spring Boot, Springdoc e drivers PostgreSQL, além de evitar alterações diretas em migrations já aplicadas.
