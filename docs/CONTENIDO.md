# Contenido del sitio: DevLog y Acerca de

> Dos páginas públicas del sitio, accesibles desde el menú principal. No son relleno: son la **presentación del proyecto** ante quien lo evalúe.
> Este documento define qué son, quién las escribe, cuándo y con qué reglas. El agente lo sigue al pie de la letra.

## 0. Reglas que aplican a las dos páginas

1. **Primera persona, voz del propietario.** Es su sitio: «construí», «decidí», «aprendí».
2. **Conciso y legible.** Frases cortas. Nada de jerga sin explicar. Un lector debe entender cada entrada en menos de un minuto.
3. **Valor sobre volumen.** Cada línea debe responder: ¿qué se hizo?, ¿por qué?, ¿qué se aprendió? Si una línea no aporta, se quita.
4. **Honestidad:** nada de métricas que no se hayan medido, ni resultados que no se hayan verificado. Si algo no se midió, no se escribe.
5. **Nunca se menciona el contexto laboral.** Ni la empresa, ni la vacante, ni la postulación, ni el proceso de selección. El sitio habla del proyecto y de su autor, no de para qué se hizo.
6. **Sin datos sensibles:** nada de credenciales, IPs privadas, rutas internas del servidor ni nombres de terceros sin permiso.
7. **Aprobación del propietario** antes de publicar cualquier texto de estas dos páginas.

---

## 1. DevLog

### Qué es

El registro público de la construcción del proyecto: **una entrada por sesión de trabajo**, con la fecha en que se ejecutó y los pasos realizados, en forma concisa.

Es la pieza que muestra el proceso, no solo el resultado: decisiones, problemas reales y cómo se resolvieron.

### Quién lo escribe y cuándo

**El agente, al cerrar cada sesión**, como parte del ritual de cierre (`CLAUDE.md` §8). Es un paso obligatorio, no opcional.

- La fuente es la bitácora técnica (`docs/BITACORA.md`), pero **el DevLog no es una copia**: es la versión legible y con criterio de lo más importante de la sesión.
- La entrada se crea por la API de administración o por seed, y queda en la tabla `devlog_entry` (ver `V2__devlog.sql`).
- La primera entrada (S0) se crea en S1, cuando ya existe el sitio.

### Formato de cada entrada

| Campo | Qué va | Límite |
|---|---|---|
| `session_code` | `S0`, `S1`, … | — |
| `executed_on` | Fecha real de la sesión | — |
| `title` | Una frase que resuma el objetivo de la sesión | ≤ 160 car. |
| `summary` | 1–2 frases: qué se logró y qué quedó | ≤ 400 car. |
| `steps_md` | 3 a 6 viñetas, una por paso relevante | cada una ≤ 200 car. |
| `metrics` | Chips opcionales: tests, cobertura, commits, imágenes | solo lo medido |
| `status` | `BORRADOR` hasta que el propietario apruebe | — |

### Cómo se escribe una entrada (reglas de estilo)

- **Título:** el objetivo, no el hito. «Dejar el esqueleto corriendo en el VPS» mejor que «M0».
- **Resumen:** qué cambió para el proyecto, en una frase. Sin «se hizo».
- **Viñetas:** verbos en pasado y en primera persona. Una idea por viñeta. Sin subordinadas largas.
- **Nada de relleno:** sin «se procedió a», sin «se llevó a cabo», sin adverbios vacíos.
- **Un problema real vale más que un éxito plano:** si algo falló y se resolvió, se cuenta en una línea. Es lo que hace creíble el proceso.
- **Métricas:** solo las que existen. «6 tests en verde» sí; «alta cobertura» no.

### Ejemplo de formato (NO es contenido real: es la plantilla)

```markdown
Título:   Levantar el esqueleto y entender el servidor
Resumen:  Dejé la aplicación corriendo en el VPS y verifiqué que el CI estaba en verde.
          El servidor ya tenía Caddy y PostgreSQL, así que el proyecto se adaptó a ellos.
Viñetas:
- Leí la base de conocimiento del servidor antes de proponer nada: evitó instalar cosas que ya estaban.
- Levanté la app con Docker Compose y comprobé /actuator/health.
- Dejé el CI en verde: 6 tests, incluidas las reglas de arquitectura.
- Detecté que el puerto no estaba publicado en loopback; lo corregí antes de desplegar.
Métricas: tests 6 · commits 4
```

### Cómo se ve

- Una tarjeta por sesión, ordenadas de la más reciente a la más antigua.
- Fecha visible y código de sesión como distintivo.
- Viñetas con buena tipografía y aire; nunca un bloque de texto corrido.
- Chips de métricas cuando existan.
- La estética definitiva se aplica en la sesión de pulido; en el MVP debe ser **limpia y legible**, no vistosa.

---

## 2. Acerca de

### Qué es

Una página que presenta al propietario **de forma personal**: quién es, por qué hizo este proyecto, cómo trabaja y qué le interesa. Es la única página del sitio que habla de la persona, no del código.

### Quién la escribe

El propietario, a través de una **entrevista** que dirige el agente en la sesión S4 (`docs/SESIONES.md`). El agente pregunta, ordena las respuestas y redacta; **el propietario aprueba el texto final antes de publicarlo**.

**El agente no inventa nada.** Si una respuesta es escueta, no se adorna. Si el propietario prefiere no responder algo, se omite sin comentario.

### Estructura recomendada

Cuatro bloques cortos, en este orden:

1. **Quién soy** — nombre, a qué me dedico, desde dónde escribo. 2–3 frases.
2. **Por qué este proyecto** — qué me interesaba demostrar y por qué ese tema. 2–4 frases.
3. **Cómo trabajo** — qué valoro, cómo aprendo, cómo afronto lo que no sé. 3–5 viñetas o un párrafo corto.
4. **Fuera del código** — algo personal que humanice: qué hago en mi tiempo, qué me influye. Opcional; si el propietario no quiere, se omite.

Extensión total: **entre 150 y 300 palabras**. Es una página de presentación, no una autobiografía.

### Reglas específicas

- Tono: el que el propietario elija en la entrevista (formal o cercano). Sin humor forzado.
- Sin autobombo: nada de «experto», «líder», «apasionado». Lo dicen los hechos, no los adjetivos.
- Sin mencionar la empresa ni la vacante (regla 5 de §0).
- Si se menciona experiencia previa, en una línea y sin cifras que no se hayan verificado.
- La página se guarda como `page` con slug `acerca-de`.

### Guía de la entrevista (S4)

El agente hace las preguntas **en bloques de tres o cuatro** y espera las respuestas antes de seguir. No las hace todas de golpe.

**Bloque 1 — Identidad y voz**
1. ¿Cómo quieres que te presente? ¿Nombre completo tal como aparece en tu perfil profesional?
2. ¿Desde dónde escribes? ¿Quieres que aparezca la ciudad?
3. ¿Tono formal o cercano? ¿Te parece bien algo de humor o prefieres cero?

**Bloque 2 — Qué haces y por qué este proyecto**
4. Si alguien te pregunta «¿a qué te dedicas?» fuera del trabajo, ¿qué respondes en una frase?
5. ¿Qué te motivó a construir este proyecto? ¿Qué te apetecía demostrar?
6. ¿Por qué blockchain y no otro tema?

**Bloque 3 — Cómo trabajas**
7. ¿Cómo te mantienes al día? ¿Qué haces cuando algo no sabes?
8. ¿Qué valoras en un equipo de trabajo?
9. ¿Qué es lo que más te gusta hacer dentro de un proyecto?
10. ¿Qué has aprendido en este proyecto que no sabías antes de empezarlo?

**Bloque 4 — Lo personal (opcional)**
11. ¿Qué haces fuera del trabajo? (lecturas, deporte, familia, hobbies)
12. ¿Algo que te haya influido: un libro, una persona, una tecnología?
13. ¿Hay algo que quieras que se sepa de ti y que no encaje en ninguna pregunta?

**Cierre de la entrevista**
- El agente redacta un borrador con la estructura de arriba, en la voz del propietario.
- Lo muestra completo, en texto plano, y pide cambios.
- Solo tras el «ok» del propietario se publica en el sitio.

---

## 3. Dónde vive cada cosa

| Contenido | Dónde | Quién lo crea |
|---|---|---|
| Entradas del DevLog | Tabla `devlog_entry` (`V2__devlog.sql`) | El agente, al cerrar cada sesión |
| Página «Acerca de» | Tabla `page`, slug `acerca-de` | El agente, tras la entrevista de S4 |
| Bitácora técnica | `docs/BITACORA.md` | El agente, al cerrar cada sesión |
| Formato y reglas | Este documento | — |

**Menú del sitio:** Artículos · Glosario · DevLog · Acerca de. Las dos últimas son enlaces de primer nivel, visibles desde cualquier página.
