package com.redesblockchain.modules.savings.application;

import com.redesblockchain.modules.savings.domain.Cuota;

import java.math.BigDecimal;

/** Cuota de la tabla de amortizacion tal como la devuelve la API. */
public record CuotaDto(int numero, BigDecimal cuota, BigDecimal interes, BigDecimal amortizacion, BigDecimal saldo) {

    public static CuotaDto de(Cuota cuota) {
        return new CuotaDto(cuota.numero(), cuota.cuota(), cuota.interes(), cuota.amortizacion(), cuota.saldo());
    }
}
