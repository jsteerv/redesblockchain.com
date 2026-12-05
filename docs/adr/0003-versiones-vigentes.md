# ADR 0003 — Versiones vigentes de la pila

**Estado:** aceptada · **Fecha:** 2026-12-05

## Contexto

El esqueleto se publicó con versiones de finales de 2024. En S0 toca comprobar
cuáles son las versiones estables vigentes de Java 21 LTS, Spring Boot 3.x,
Maven, Node 22, React y Vite, y decidir si se actualiza algo.

Comprobación hecha el 2026-12-05 contra las fuentes oficiales (Maven Central,
registro de npm, `nodejs.org/dist`, API de Adoptium), no de memoria.

## Versiones comprobadas

| Componente | En el proyecto | Vigente | Nota |
|---|---|---|---|
| Java (LTS) | 21 (`eclipse-temurin:21-jre-alpine`) | 21.0.13.1 | La etiqueta Docker `21` ya trae el último parche |
| Spring Boot | 3.3.5 | **3.5.16** (última 3.x) · 4.2.0 (última estable) | 3.5 es la última línea 3.x |
| springdoc-openapi | 2.6.0 | 2.10.1 | 2.10.1 está compilada contra Spring Boot 3.5.16 |
| ArchUnit | 1.3.0 | 1.5.1 | |
| JaCoCo | 0.8.12 | 0.8.16 | |
| Testcontainers | 1.20.3 (fijado a mano) | 1.21.4 (la que gestiona Boot 3.5.16) | El BOM ya la gestiona: sobra el `override` |
| Maven | 3.9 (`maven:3.9-eclipse-temurin-21`) | 3.9.16 (última 3.9.x) · 3.10.2 · 4.0.0-rc-7 | La etiqueta Docker `3.9` ya trae 3.9.16 |
| Node | 22 (`node:22-alpine`) | 22.23.5 | Node 22 está en mantenimiento (fin: 2027-04-30); 24.23.0 y 26.14.0 son las LTS siguientes |
| React | 18.3.1 | 19.3.1 | |
| Vite | 5.4.9 | 8.4.1 | |
| `@vitejs/plugin-react` | 4.3.2 | 6.3.1 | |
| react-router-dom | 6.26.2 | 7.18.7 | |
| TypeScript | 5.6.3 | 7.0.2 (nueva major) · 5.9.3 (última 5.x) | |
| Vitest | 2.1.3 | 5.1.2 | |

## Decisión propuesta

1. **Java 21 y Node 22 se quedan.** Son requisito del propietario y las
   etiquetas Docker ya apuntan al último parche de su línea. Node solo se usa
   en la etapa de compilación de la imagen.
2. **Spring Boot sube a 3.5.16** (última 3.x), con springdoc 2.10.1. Se
   actualizan de paso ArchUnit (1.5.1) y JaCoCo (0.8.16), y se quita el
   `override` de Testcontainers para que lo gestione el BOM.
3. **El frontend sube a React 19.3.1 y Vite 8.4.1**, con
   `@vitejs/plugin-react` 6.3.1, react-router-dom 7.18.7 y Vitest 5.1.2.
   **TypeScript se queda en 5.9.3**: la 7 es una major recién salida y no
   aporta nada al MVP.
4. **Versiones exactas en `package.json`** (sin `^`), para que la compilación
   sea reproducible aunque todavía no exista `package-lock.json`.

El CI es el verificador: `mvn -B verify` y `npm run build` tienen que seguir
en verde. Si algo no se arregla rápido, se revierte el cambio y `main` sigue
desplegable.

## Alternativas consideradas

- **Spring Boot 4.2.0:** es la línea con soporte. Se descarta en M0 porque el
  requisito del propietario es Spring Boot 3.x y porque 4.x arrastra cambios
  de Spring Framework 7 y de springdoc (3.x) que no aporta nada al esqueleto.
  Volver a evaluarlo cuando haya código de negocio.
- **Quedarse en 3.3.5:** cero riesgo, pero es una versión de 2024 sin
  correcciones; no es una decisión defendible en una revisión.
- **Actualizar el frontend en S3, cuando se construya el panel:** se descarta
  porque hacerlo ahora, con cuatro pantallas de ejemplo, cuesta minutos; con
  el panel completo costaría una migración.
- **TypeScript 7:** major recién publicada; el riesgo no compensa.

## Consecuencias

- El esqueleto queda con versiones de 2026 en las piezas que lo necesitan.
- La actualización es un PR pequeño y reversible, verificado por el CI.
- `docs/CONTEXTO_TECNICO.md` y `README.md` siguen diciendo «Spring Boot 3»:
  no cambia la línea.
