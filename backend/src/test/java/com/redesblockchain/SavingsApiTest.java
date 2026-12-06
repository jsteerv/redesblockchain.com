package com.redesblockchain;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API del modulo savings: depositos, prestamos con colateral, amortizacion y liquidacion.
 * El ADMIN opera; el EDITOR no llega.
 */
class SavingsApiTest extends ApiTest {

    private static final String DEPOSITO = """
            {"nombre": "Ahorro en USDC", "moneda": "USDC", "tasaAnual": 0.085, "importeInicial": 1000.00}
            """;

    /** 10 000 USDC a 12 % anual a 12 meses, con 10 ETH a 2000 USDC de colateral. */
    private static final String PRESTAMO = """
            {"nombre": "Prestamo en USDC", "moneda": "USDC", "tasaAnual": 0.12, "capital": 10000.00,
             "plazoMeses": 12,
             "colateral": {"activo": "ETH", "cantidad": 10, "precio": 2000.00,
                           "umbralLiquidacion": 0.8, "bonificacion": 0.05}}
            """;

    // ---------- Depositos ----------

    @Test
    void shouldAbrirUnDepositoWhenLosDatosSonValidos() throws Exception {
        mockMvc.perform(post("/api/v1/savings/depositos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(DEPOSITO))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", matchesPattern("/api/v1/savings/planes/\\d+")))
            .andExpect(jsonPath("$.tipo").value("DEPOSITO"))
            .andExpect(jsonPath("$.estado").value("ACTIVO"))
            .andExpect(jsonPath("$.moneda").value("USDC"))
            .andExpect(jsonPath("$.tasaAnual").value(0.085))
            .andExpect(jsonPath("$.saldo").value(1000.00))
            .andExpect(jsonPath("$.colateral").doesNotExist())
            .andExpect(jsonPath("$.factorDeSalud").doesNotExist())
            .andExpect(jsonPath("$.liquidable").value(false));
    }

    @Test
    void shouldIngresarYRetirarWhenElDepositoEstaActivo() throws Exception {
        Long id = crearDeposito();

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/depositos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"importe\": 500.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.saldo").value(1500.00));

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/retiros").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"importe\": 1500.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.saldo").value(0.00))
            .andExpect(jsonPath("$.estado").value("CERRADO"));

        // El extracto empieza con el deposito de apertura y explica todo el saldo.
        mockMvc.perform(get("/api/v1/savings/planes/" + id + "/movimientos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[*].tipo").value(contains("DEPOSITO", "DEPOSITO", "RETIRO")))
            .andExpect(jsonPath("$[*].saldoResultante").value(contains(1000.00, 1500.00, 0.00)));
    }

    @Test
    void shouldDevolver409WhenSeRetiraMasDelSaldo() throws Exception {
        Long id = crearDeposito();

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/retiros").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"importe\": 1000.01}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SALDO_INSUFICIENTE"));
    }

    @Test
    void shouldNoDevengarWhenNoHaPasadoNiUnDia() throws Exception {
        Long id = crearDeposito();

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/intereses").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.saldo").value(1000.00));

        mockMvc.perform(get("/api/v1/savings/planes/" + id + "/movimientos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldDevolver400ConErroresPorCampoWhenLosDatosNoSonValidos() throws Exception {
        String invalido = """
                {"nombre": " ", "moneda": "usdc", "tasaAnual": 1.5, "importeInicial": 0}
                """;

        mockMvc.perform(post("/api/v1/savings/depositos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(invalido))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.errors[?(@.field == 'nombre')]").isNotEmpty())
            .andExpect(jsonPath("$.errors[?(@.field == 'moneda')]").isNotEmpty())
            .andExpect(jsonPath("$.errors[?(@.field == 'tasaAnual')]").isNotEmpty())
            .andExpect(jsonPath("$.errors[?(@.field == 'importeInicial')]").isNotEmpty());
    }

    // ---------- Prestamos ----------

    @Test
    void shouldConcederElPrestamoWhenElColateralCubreLaDeuda() throws Exception {
        mockMvc.perform(post("/api/v1/savings/prestamos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(PRESTAMO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tipo").value("PRESTAMO"))
            .andExpect(jsonPath("$.saldo").value(10000.00))
            .andExpect(jsonPath("$.plazoMeses").value(12))
            .andExpect(jsonPath("$.colateral.activo").value("ETH"))
            .andExpect(jsonPath("$.colateral.valor").value(20000.00))
            .andExpect(jsonPath("$.factorDeSalud").value(1.6))
            .andExpect(jsonPath("$.liquidable").value(false));
    }

    @Test
    void shouldDevolver400WhenElColateralNoCubreElPrestamo() throws Exception {
        String sinCobertura = PRESTAMO.replace("\"cantidad\": 10", "\"cantidad\": 1");

        mockMvc.perform(post("/api/v1/savings/prestamos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(sinCobertura))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    @Test
    void shouldDevolverLaTablaDeAmortizacionWhenSePide() throws Exception {
        Long id = crearPrestamo();

        mockMvc.perform(get("/api/v1/savings/planes/" + id + "/amortizacion").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(12))
            .andExpect(jsonPath("$[0].numero").value(1))
            .andExpect(jsonPath("$[0].cuota").value(888.49))
            .andExpect(jsonPath("$[0].interes").value(100.00))
            .andExpect(jsonPath("$[0].amortizacion").value(788.49))
            .andExpect(jsonPath("$[0].saldo").value(9211.51))
            .andExpect(jsonPath("$[11].numero").value(12))
            .andExpect(jsonPath("$[11].saldo").value(0.00));
    }

    @Test
    void shouldPagarUnaCuotaWhenElPrestamoEstaActivo() throws Exception {
        Long id = crearPrestamo();

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/cuotas").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.saldo").value(9211.51))
            .andExpect(jsonPath("$.cuotasPagadas").value(1))
            .andExpect(jsonPath("$.estado").value("ACTIVO"));

        mockMvc.perform(get("/api/v1/savings/planes/" + id + "/movimientos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[*].tipo").value(contains("DESEMBOLSO", "INTERES", "AMORTIZACION")))
            .andExpect(jsonPath("$[1].importe").value(100.00))
            .andExpect(jsonPath("$[2].importe").value(788.49))
            .andExpect(jsonPath("$[2].saldoResultante").value(9211.51));
    }

    @Test
    void shouldLiquidarWhenElFactorDeSaludEsMenorQueUno() throws Exception {
        Long id = crearPrestamo();

        mockMvc.perform(put("/api/v1/savings/planes/" + id + "/colateral/precio").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"precio\": 1100.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.factorDeSalud").value(0.88))
            .andExpect(jsonPath("$.liquidable").value(true));

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/liquidacion").with(comoAdmin()).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("LIQUIDADO"))
            .andExpect(jsonPath("$.saldo").value(0.00))
            // 10 000 + 5 % = 10 500 USDC, que a 1100 USDC/ETH son 9,54545455 ETH.
            .andExpect(jsonPath("$.colateral.cantidad").value(0.45454545))
            .andExpect(jsonPath("$.liquidable").value(false));

        mockMvc.perform(get("/api/v1/savings/planes/" + id + "/movimientos").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[1].tipo").value("LIQUIDACION"))
            .andExpect(jsonPath("$[1].importe").value(10000.00));
    }

    @Test
    void shouldDevolver409WhenSeLiquidaUnPrestamoSano() throws Exception {
        Long id = crearPrestamo();

        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/liquidacion").with(comoAdmin()).with(csrf()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("NO_LIQUIDABLE"));
    }

    @Test
    void shouldDevolver409WhenLaOperacionNoCorrespondeAlTipoDePlan() throws Exception {
        Long deposito = crearDeposito();

        mockMvc.perform(post("/api/v1/savings/planes/" + deposito + "/cuotas").with(comoAdmin()).with(csrf()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("TIPO_NO_ADMITIDO"));

        mockMvc.perform(get("/api/v1/savings/planes/" + deposito + "/amortizacion").with(comoAdmin()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("TIPO_NO_ADMITIDO"));
    }

    // ---------- Comun ----------

    @Test
    void shouldRegistrarEventosWhenSeOpera() throws Exception {
        Long id = crearDeposito();
        mockMvc.perform(post("/api/v1/savings/planes/" + id + "/depositos").with(comoAdmin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"importe\": 500.00}"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/outbox").with(comoAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].type").value(hasItem("ahorro.creado")))
            .andExpect(jsonPath("$[*].type").value(hasItem("ahorro.deposito")))
            .andExpect(jsonPath("$[0].aggregateType").value("savings_plan"))
            .andExpect(jsonPath("$[0].payload.saldo").value(1500.00));
    }

    @Test
    void shouldDevolver404WhenElPlanNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/savings/planes/999999").with(comoAdmin()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    private Long crearDeposito() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/savings/depositos").with(comoAdmin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(DEPOSITO))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(resultado);
    }

    private Long crearPrestamo() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/savings/prestamos").with(comoAdmin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(PRESTAMO))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(resultado);
    }
}
