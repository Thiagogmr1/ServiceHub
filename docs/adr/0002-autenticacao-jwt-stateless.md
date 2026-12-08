# ADR-0002 — Autenticação stateless com JWT e admin por variável de ambiente

- **Status:** Aceito
- **Data:** 2026-12-08

## Contexto

A API precisa proteger recursos de clientes, prestadores, catálogo e métricas administrativas sem manter estado de sessão no servidor, evitando também senhas administrativas fixas no código-fonte em produção.

## Decisão

Adotamos autenticação stateless com JWT (`Authorization: Bearer <token>`) validado por `JwtAuthFilter` antes do `UsernamePasswordAuthenticationFilter`, com controle de papéis (`USER` e `ADMIN`). As credenciais do administrador inicial e o segredo JWT são lidos de variáveis de ambiente (`ADMIN_EMAIL`, `ADMIN_PASSWORD`, `JWT_SECRET`).

## Consequências

- **Positivas:** Escalabilidade horizontal sem sessão em memória, separação clara entre rotas públicas e administrativas e proteção de segredos fora do repositório Git.
- **Negativas / Custos:** Tokens emitidos permanecem válidos até a expiração; qualquer rotação de `JWT_SECRET` invalida sessões ativas imediatamente.
