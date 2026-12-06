package com.redesblockchain.modules.savings.application;

import com.redesblockchain.modules.outbox.application.OutboxService;
import com.redesblockchain.modules.outbox.domain.EventoDominio;
import com.redesblockchain.modules.savings.domain.Colateral;
import com.redesblockchain.modules.savings.domain.Liquidacion;
import com.redesblockchain.modules.savings.domain.MovimientoPlan;
import com.redesblockchain.modules.savings.domain.PlanAhorro;
import com.redesblockchain.modules.savings.domain.Tasa;
import com.redesblockchain.modules.savings.infrastructure.MovimientoPlanRepository;
import com.redesblockchain.modules.savings.infrastructure.PlanAhorroRepository;
import com.redesblockchain.shared.audit.AuditService;
import com.redesblockchain.shared.domain.RecursoNoEncontrado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Casos de uso del modulo savings. Cada operacion cambia el plan, anota sus movimientos,
 * deja un rastro de auditoria y, cuando el hecho es relevante, registra un evento de
 * dominio: todo en la misma transaccion.
 */
@Service
public class SavingsService {

    private static final String ENTIDAD = "savings_plan";

    private final PlanAhorroRepository planes;
    private final MovimientoPlanRepository movimientos;
    private final AuditService auditoria;
    private final OutboxService outbox;
    private final Clock clock;

    public SavingsService(PlanAhorroRepository planes, MovimientoPlanRepository movimientos,
                          AuditService auditoria, OutboxService outbox, Clock clock) {
        this.planes = planes;
        this.movimientos = movimientos;
        this.auditoria = auditoria;
        this.outbox = outbox;
        this.clock = clock;
    }

    // ---------- Consulta ----------

    @Transactional(readOnly = true)
    public List<PlanDto> listar() {
        return planes.findAllByOrderByCreatedAtDescIdDesc().stream().map(PlanDto::de).toList();
    }

    @Transactional(readOnly = true)
    public PlanDto obtener(Long id) {
        return PlanDto.de(obtenerEntidad(id));
    }

    @Transactional(readOnly = true)
    public List<MovimientoDto> movimientos(Long id) {
        obtenerEntidad(id);
        return movimientos.findByPlanIdOrderByCreatedAtAscIdAsc(id).stream().map(MovimientoDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CuotaDto> amortizacion(Long id) {
        return obtenerEntidad(id).tablaAmortizacion().stream().map(CuotaDto::de).toList();
    }

    // ---------- Depositos ----------

    @Transactional
    public PlanDto crearDeposito(DepositoRequest datos, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = PlanAhorro.deposito(datos.nombre(), datos.moneda(), new Tasa(datos.tasaAnual()),
                datos.importeInicial(), now);
        return guardarNuevo(plan, actorId, "SAVINGS_DEPOSIT_CREATED", "ahorro.creado", now);
    }

    @Transactional
    public PlanDto depositar(Long id, ImporteRequest datos, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        MovimientoPlan movimiento = plan.depositar(datos.importe(), now);
        return guardar(id, actorId, "SAVINGS_DEPOSIT", "ahorro.deposito", antes, plan, List.of(movimiento));
    }

    @Transactional
    public PlanDto retirar(Long id, ImporteRequest datos, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        MovimientoPlan movimiento = plan.retirar(datos.importe(), now);
        return guardar(id, actorId, "SAVINGS_WITHDRAWAL", "ahorro.retiro", antes, plan, List.of(movimiento));
    }

    /** Devenga el interes pendiente. Si no hay nada que devengar, no deja rastro ni evento. */
    @Transactional
    public PlanDto devengarInteres(Long id, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        List<MovimientoPlan> nuevos = plan.devengarInteres(now).map(List::of).orElseGet(List::of);
        if (nuevos.isEmpty()) {
            return antes;
        }
        return guardar(id, actorId, "SAVINGS_INTEREST_ACCRUED", "ahorro.interes", antes, plan, nuevos);
    }

    // ---------- Prestamos ----------

    @Transactional
    public PlanDto crearPrestamo(PrestamoRequest datos, Long actorId) {
        Instant now = clock.instant();
        ColateralRequest c = datos.colateral();
        Colateral colateral = new Colateral(c.activo(), c.cantidad(), c.precio(), c.umbralLiquidacion(),
                c.bonificacion());
        PlanAhorro plan = PlanAhorro.prestamo(datos.nombre(), datos.moneda(), new Tasa(datos.tasaAnual()),
                datos.capital(), datos.plazoMeses(), colateral, now);
        return guardarNuevo(plan, actorId, "SAVINGS_LOAN_CREATED", "prestamo.creado", now);
    }

    @Transactional
    public PlanDto pagarCuota(Long id, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        List<MovimientoPlan> nuevos = plan.pagarCuota(now);
        return guardar(id, actorId, "SAVINGS_INSTALLMENT_PAID", "prestamo.cuota_pagada", antes, plan, nuevos);
    }

    /** El precio del colateral es un dato de mercado: se audita, pero no genera evento. */
    @Transactional
    public PlanDto actualizarPrecio(Long id, PrecioRequest datos, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        plan.actualizarPrecioColateral(datos.precio(), now);
        return guardar(id, actorId, "SAVINGS_COLLATERAL_PRICE_UPDATED", null, antes, plan, List.of());
    }

    @Transactional
    public PlanDto liquidar(Long id, Long actorId) {
        Instant now = clock.instant();
        PlanAhorro plan = obtenerEntidad(id);
        PlanDto antes = PlanDto.de(plan);
        Liquidacion liquidacion = plan.liquidar(now);
        return guardar(id, actorId, "SAVINGS_LOAN_LIQUIDATED", "prestamo.liquidado", antes, plan,
                List.of(liquidacion.movimiento()));
    }

    // ---------- Comun ----------

    private PlanAhorro obtenerEntidad(Long id) {
        return planes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontrado(ENTIDAD, String.valueOf(id)));
    }

    private PlanDto guardarNuevo(PlanAhorro plan, Long actorId, String accion, String tipoEvento, Instant now) {
        planes.save(plan);
        movimientos.save(MovimientoPlan.apertura(plan, now));
        PlanDto creado = PlanDto.de(plan);
        auditoria.registrar(actorId, accion, ENTIDAD, plan.getId(), null, creado);
        outbox.registrar(new EventoDominio(ENTIDAD, plan.getId(), tipoEvento, creado));
        return creado;
    }

    private PlanDto guardar(Long id, Long actorId, String accion, String tipoEvento, PlanDto antes,
                            PlanAhorro plan, List<MovimientoPlan> nuevos) {
        nuevos.forEach(movimientos::save);
        PlanDto despues = PlanDto.de(plan);
        auditoria.registrar(actorId, accion, ENTIDAD, id, antes, despues);
        if (tipoEvento != null) {
            outbox.registrar(new EventoDominio(ENTIDAD, id, tipoEvento, despues));
        }
        return despues;
    }
}
