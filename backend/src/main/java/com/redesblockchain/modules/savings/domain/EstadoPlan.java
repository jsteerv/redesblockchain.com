package com.redesblockchain.modules.savings.domain;

/** ACTIVO: admite operaciones. CERRADO: sin saldo o sin cuotas. LIQUIDADO: el colateral pago la deuda. */
public enum EstadoPlan {
    ACTIVO,
    CERRADO,
    LIQUIDADO
}
