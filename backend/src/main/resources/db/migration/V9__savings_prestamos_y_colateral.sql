-- ============================================================
-- V9 — Modulo savings: prestamos, colateral y saldo (S3)
-- ============================================================

-- V1 dejo savings_plan con lo minimo (nombre, tipo, capital, tasa y plazo). El modelo
-- de dominio necesita ademas el saldo actual, el colateral del prestamo y por donde
-- va la amortizacion. La tabla esta vacia: las columnas se anaden con valor por defecto.
ALTER TABLE savings_plan
    ADD COLUMN balance               NUMERIC(18,2) NOT NULL DEFAULT 0,
    ADD COLUMN collateral_asset      VARCHAR(10),
    ADD COLUMN collateral_amount     NUMERIC(18,8),
    ADD COLUMN collateral_price      NUMERIC(18,2),
    ADD COLUMN liquidation_threshold NUMERIC(5,4),
    ADD COLUMN liquidation_bonus     NUMERIC(5,4),
    ADD COLUMN paid_installments     INT           NOT NULL DEFAULT 0,
    ADD COLUMN last_accrual_at       TIMESTAMPTZ,
    ADD COLUMN updated_at            TIMESTAMPTZ   NOT NULL DEFAULT now();

-- V1 definio currency como CHAR(3) con valor por defecto 'USDC', que no cabe en tres
-- caracteres: un INSERT sin moneda falla, y USDC, USDT o WBTC no se pueden guardar.
-- Se ensancha a VARCHAR(10); el ensanchado no pierde datos aunque la tabla tenga filas.
ALTER TABLE savings_plan
    ALTER COLUMN currency TYPE VARCHAR(10);

-- El estado y el tipo solo pueden tomar los valores que conoce el dominio.
ALTER TABLE savings_plan
    ADD CONSTRAINT savings_plan_kind_chk   CHECK (kind IN ('DEPOSITO', 'PRESTAMO')),
    ADD CONSTRAINT savings_plan_status_chk CHECK (status IN ('ACTIVO', 'CERRADO', 'LIQUIDADO'));

-- Saldo que deja cada movimiento: sin el, el extracto no se puede leer sin recalcular
-- todos los anteriores. DESEMBOLSO es la entrega del capital de un prestamo.
ALTER TABLE savings_movement
    ADD COLUMN balance_after NUMERIC(18,2) NOT NULL DEFAULT 0;

ALTER TABLE savings_movement
    ADD CONSTRAINT savings_movement_kind_chk
        CHECK (kind IN ('DEPOSITO', 'RETIRO', 'INTERES', 'AMORTIZACION', 'LIQUIDACION', 'DESEMBOLSO'));

-- V1 creo el indice del extracto sin indicar que consulta optimiza (ESTANDARES §5).
COMMENT ON INDEX idx_movement_plan IS
    'Optimiza el extracto de un plan: sus movimientos del mas reciente al mas antiguo.';
