# ADR 0010 — pnpm como gestor de paquetes del frontend

**Estado:** aceptada · **Fecha:** 2026-12-06 · **Sesión:** S3

## Contexto

El frontend se instalaba con `npm install` sin lock file: el CI y la imagen resolvían las
versiones cada vez, y no había caché. El host donde se desarrolla no tiene npm; sí tiene
pnpm, que es el gestor de paquetes del servidor. El propietario decidió que el frontend
pase a pnpm.

## Decisión

- `frontend/pnpm-lock.yaml` es el lock file, generado con `pnpm install --lockfile-only`
  y versionado. El campo `packageManager` de `package.json` fija la versión de pnpm.
- El CI instala con `pnpm install --frozen-lockfile`: si el lock file no corresponde al
  `package.json`, el job falla en lugar de resolver versiones nuevas.
- La etapa de frontend del `Dockerfile` activa pnpm con `corepack` y usa la versión del
  campo `packageManager`, sin instalar nada global a mano.
- `package.json` declara `pnpm.onlyBuiltDependencies: ["esbuild"]`. pnpm 10 y posteriores
  no ejecutan los scripts de instalación de las dependencias salvo que se listen; con npm
  el de esbuild se ejecutaba siempre.
- Los tests del frontend siguen ejecutándose solo en el CI.

## Alternativas descartadas

- **Generar `package-lock.json` con npm:** el host no lo tiene; obligaba a usar un
  contenedor de Node solo para eso.
- **Quedarse con npm sin lock file:** installs no deterministas y sin caché.
- **Yarn:** no está instalado en el host y no aporta nada frente a pnpm.

## Consecuencias

- Las versiones instaladas son las del lock file; cambiarlas es un cambio explícito.
- `npm` deja de ser el gestor del frontend: quien aporta código usa `pnpm install`.
- pnpm no ejecuta los scripts de instalación de las dependencias nuevas salvo que se
  añadan a `onlyBuiltDependencies`.
