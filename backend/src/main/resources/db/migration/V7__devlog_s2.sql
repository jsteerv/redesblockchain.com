-- ============================================================
-- V7 — DevLog: entrada de S2
--
-- Formato y reglas de escritura: docs/CONTENIDO.md §1.
-- Texto aprobado por el propietario antes de publicar.
-- ============================================================

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S2', '2026-12-05',
        'Dar identidad al panel y definir su API',
        'El panel ya tiene quién entra y con qué permisos, y una API documentada para lo que construya la interfaz. Cada acción queda registrada y la suite de seguridad pasa en verde.',
        '- Sustituí el usuario por defecto de Spring Security por un módulo de usuarios: sesión con cookie HttpOnly, bcrypt con coste 12, CSRF y dos roles.
- Añadí límite de tasa por IP y bloqueo temporal de la cuenta tras cinco fallos, con el reloj inyectado para poder probar el desbloqueo sin esperas.
- Construí la API `/api/v1` para artículos, páginas, taxonomías, medios y DevLog, con DTO, validación, errores RFC 7807 y paginación.
- Hice que la autorización se compruebe en el servidor, endpoint por endpoint: un test recorre las 32 rutas con sesión, sin sesión y con rol insuficiente.
- Un test falló al borrar una categoría en uso: la sesión de Hibernate compartida retenía la referencia. Lo reescribí con una transacción por paso, como en producción.
- Registré cada acción del panel en `audit_log` dentro de la misma transacción, y la migración V6 revocó al rol de la aplicación el permiso de modificar o borrar esos rastros.',
        '{"tests": 244}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
