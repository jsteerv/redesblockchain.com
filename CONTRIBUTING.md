# Cómo contribuir en este repositorio

## Flujo (trunk-based)

- `main` es siempre desplegable: cada PR aprobado se integra y se publica la imagen.
- Ramas cortas y con nombre explícito: `feat/<que>`, `fix/<que>`, `chore/<que>`, `docs/<que>`.
- Pull Request obligatorio: **dos aprobaciones** (una del propietario del proyecto) antes de integrar.
- Commits convencionales: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `ci:`, `chore:`.
- Un commit = un paso coherente, con los tests en verde.

## Antes de abrir el PR

```bash
cd backend  && mvn -B verify           # compila, tests, ArchUnit, cobertura
cd frontend && pnpm run build       # typecheck + build de la SPA
docker compose up -d --build        # el conjunto levanta
```

Si algo falla en CI, se corrige en el PR: **no** se mergea con CI en rojo.

## Revisión

- El PR describe **qué** cambió y **por qué**, cómo se prueba y qué riesgos tiene.
- Si toca el backend, el PR incluye la captura o el caso de prueba del comportamiento nuevo.
- Si toca la base de datos, incluye la migración y el motivo de cada índice.

## Límites

- No se suben secretos: `.env` está en `.gitignore`.
- No se commitea `target/`, `node_modules/` ni `dist/`.
- No se instalan dependencias en el host: todo lo que se ejecuta corre en contenedores.
