# ADR 0007 — Modelo de dominio del módulo savings

**Estado:** aceptada · **Fecha:** 2026-12-06 · **Sesión:** S3

## Contexto

El PRD (B6) pide el dominio financiero de un protocolo de lending DeFi —depósitos,
préstamos, tasa de interés, amortización, colateral y liquidación— tomando Aave como
referencia, sin integración con la cadena. V1 dejó `savings_plan` y `savings_movement`
con lo mínimo (nombre, tipo, capital, tasa, plazo e importe de cada movimiento) y sin
código que las usara.

## Decisión

### Un plan es un depósito o un préstamo, y su saldo se materializa

`PlanAhorro` es el agregado: guarda el saldo actual y devuelve, en cada operación, el
movimiento que hay que anotar. `MovimientoPlan` es el extracto, solo se añade y guarda
el saldo que deja cada anotación (`balance_after`). El saldo no se recalcula sumando
movimientos: se actualiza en la misma transacción que el extracto, que es lo que lo
explica.

### Importes y tasas

Los importes son `BigDecimal` a dos decimales con redondeo al alza en el medio
(`Importe`). La tasa es anual y en tanto por uno (`Tasa`): 0.085 es un 8,5 %.

### Depósito: interés simple diario, devengado de forma explícita

El interés de un depósito es `saldo × tasa × días / 365` desde el último devengo. Se
devenga llamando a la operación, con el reloj inyectado: el resultado es reproducible
en los tests y no hace falta un job programado. Un depósito sin saldo se cierra y no se
reabre: para volver a ahorrar se abre otro plan.

### Préstamo: amortización francesa

La cuota es constante y el interés se calcula sobre el saldo pendiente, de modo que cada
cuota amortiza más capital que la anterior. La tabla se calcula a partir de capital,
tasa y plazo, y no se guarda: es determinista y el plan lleva la cuenta de las cuotas
pagadas. La última cuota ajusta el redondeo para dejar el saldo a cero. Pagar una cuota
anota dos movimientos: interés y amortización de capital.

### Colateral y liquidación

El colateral es una cantidad de otro activo valorada al precio de mercado en la moneda
del préstamo. El factor de salud es `valor × umbral de liquidación / deuda`; por debajo
de 1 el préstamo es liquidable. Un préstamo no puede nacer liquidable.

La liquidación es total: la deuda queda saldada y quien liquida se lleva colateral por
la deuda más la bonificación, sin pasar del disponible; el prestatario recupera el
sobrante. Aave liquida por tramos (factor de cierre del 50 %); aquí no.

### Las operaciones de un tipo no se aplican al otro

Depositar en un préstamo o pedir la amortización de un depósito se rechaza con 409
`TIPO_NO_ADMITIDO`. Cada operación exige además que el plan esté activo.

### API, auditoría y eventos

La API (`/api/v1/savings`, solo ADMIN) expone planes, extracto, tabla de amortización y
las operaciones. Cada operación deja un rastro de auditoría en la misma transacción.
Las que son un hecho del dominio registran un evento en el outbox: `ahorro.creado`,
`ahorro.deposito`, `ahorro.retiro`, `ahorro.interes`, `prestamo.creado`,
`prestamo.cuota_pagada` y `prestamo.liquidado`. El precio del colateral se audita, pero
no genera evento: es un dato de mercado, no un hecho del titular.

V9 añade a las dos tablas las columnas que el modelo necesita y las restricciones
`CHECK` de tipo, estado y clase de movimiento.

## Alternativas descartadas

- **Calcular el saldo sumando los movimientos en cada consulta:** obliga a bloquear para
  que la lectura sea consistente y no aporta nada con un solo titular por plan.
- **Guardar la tabla de amortización en una tabla:** es determinista; guardarla solo
  añade una fuente de verdad que puede desincronizarse.
- **Interés compuesto por segundo, como Aave:** el devengo por días con reloj inyectado
  es comprobable y basta para un modelo de dominio.
- **Liquidación parcial:** duplica los estados (deuda y colateral a medias) sin ningún
  uso en el MVP.
- **Préstamos sin colateral:** no es el dominio del protocolo.

## Consecuencias

- El módulo modela el dominio, no es un contrato: no hay direcciones, gas ni oráculo. El
  precio del colateral lo fija quien llama a la API y la tasa es fija por plan.
- El devengo de intereses no es automático: sin una llamada explícita, un depósito no
  acumula interés.
- La tabla de amortización se recalcula en cada consulta (hasta 360 cuotas); el coste es
  despreciable frente a leerla de la base de datos.
