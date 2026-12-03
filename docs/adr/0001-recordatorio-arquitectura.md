# ADR 0001 — Arquitectura por módulos con capas dentro

**Estado:** aceptada · **Fecha:** 2026-12-03

## Contexto

El proyecto es una aplicación pequeña (contenido + panel) que debe quedar
demostrable y mantenible por una sola persona, sin equipo de plataforma.

## Decisión

Un monolito con módulos por funcionalidad (`content`, `taxonomy`, `media`,
`users`, `search`, `savings`, `engagement`, `outbox`) y, dentro de cada módulo,
cuatro capas: `api`, `application`, `domain`, `infrastructure`.

El dominio no depende de Spring ni de la infraestructura; las reglas se
verifican con tests de ArchUnit (`ArchitectureTest`).

## Alternativas consideradas

- **Monomodulo plano (paquetes por capa tecnica):** menos código, pero mezcla
  funcionalidades y hace imposible razonar sobre el alcance de un cambio.
- **Microservicios:** sobredimensionado; más infraestructura, más coste
  operativo y sin beneficio para este alcance.
- **Capa `api` fusionada con `application`:** menos ceremonia, pero mezcla
  contrato HTTP con lógica transaccional.

## Consecuencias

- Cada funcionalidad se lee en un solo lugar.
- Las reglas de dependencia dejan de ser convención y pasan a ser tests.
- El dominio se prueba sin contexto de Spring, rápido y sin base de datos.
