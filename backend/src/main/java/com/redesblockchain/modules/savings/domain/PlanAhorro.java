package com.redesblockchain.modules.savings.domain;

import com.redesblockchain.shared.domain.Conflicto;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Posicion de un titular en el protocolo: un deposito que rinde interes o un prestamo
 * con colateral. Es el agregado del modulo: el saldo, el estado y el colateral solo
 * cambian desde aqui, y cada cambio devuelve el movimiento que hay que anotar.
 *
 * <p>El saldo es el estado materializado; los movimientos son el extracto que lo explica.
 * No hay integracion con la cadena: los importes son unidades de la moneda del plan.
 */
@Entity
@Table(name = "savings_plan")
public class PlanAhorro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 160)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 20)
    private TipoPlan tipo;

    @Column(name = "currency", nullable = false, length = 10)
    private String moneda;

    @Column(name = "annual_rate", nullable = false, precision = 8, scale = 6)
    private BigDecimal tasaAnual;

    /** Importe de apertura: el deposito inicial o el capital prestado. */
    @Column(name = "principal", nullable = false, precision = 18, scale = 2)
    private BigDecimal capital;

    @Column(name = "term_months")
    private Integer plazoMeses;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoPlan estado;

    /** Saldo depositado, o capital pendiente de amortizar en un prestamo. */
    @Column(name = "balance", nullable = false, precision = 18, scale = 2)
    private BigDecimal saldo;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "activo", column = @Column(name = "collateral_asset", length = 10)),
            @AttributeOverride(name = "cantidad",
                    column = @Column(name = "collateral_amount", precision = 18, scale = 8)),
            @AttributeOverride(name = "precio",
                    column = @Column(name = "collateral_price", precision = 18, scale = 2)),
            @AttributeOverride(name = "umbralLiquidacion",
                    column = @Column(name = "liquidation_threshold", precision = 5, scale = 4)),
            @AttributeOverride(name = "bonificacion",
                    column = @Column(name = "liquidation_bonus", precision = 5, scale = 4))
    })
    private Colateral colateral;

    @Column(name = "paid_installments", nullable = false)
    private int cuotasPagadas;

    /** Momento hasta el que se ha devengado interes en un deposito. */
    @Column(name = "last_accrual_at")
    private Instant ultimoDevengo;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PlanAhorro() {
        // Requerido por JPA.
    }

    private PlanAhorro(String nombre, String moneda, Tasa tasa, BigDecimal capital, Instant now) {
        this.nombre = nombre;
        this.moneda = moneda;
        this.tasaAnual = tasa.anual();
        this.capital = Importe.redondear(capital);
        this.saldo = this.capital;
        this.estado = EstadoPlan.ACTIVO;
        this.cuotasPagadas = 0;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static PlanAhorro deposito(String nombre, String moneda, Tasa tasa, BigDecimal importeInicial, Instant now) {
        Importe.exigirPositivo(importeInicial, "El importe inicial");
        PlanAhorro plan = new PlanAhorro(nombre, moneda, tasa, importeInicial, now);
        plan.tipo = TipoPlan.DEPOSITO;
        plan.ultimoDevengo = now;
        return plan;
    }

    /**
     * Un prestamo no puede nacer liquidable: el colateral tiene que cubrir la deuda con
     * el umbral de liquidacion desde el primer dia.
     */
    public static PlanAhorro prestamo(String nombre, String moneda, Tasa tasa, BigDecimal capital, int plazoMeses,
                                      Colateral colateral, Instant now) {
        Importe.exigirPositivo(capital, "El capital");
        if (colateral == null) {
            throw new IllegalArgumentException("Un prestamo necesita colateral");
        }
        TablaAmortizacion.francesa(capital, tasa, plazoMeses);
        if (colateral.esLiquidable(Importe.redondear(capital))) {
            throw new IllegalArgumentException("El colateral no cubre el prestamo: el factor de salud seria menor que 1");
        }
        PlanAhorro plan = new PlanAhorro(nombre, moneda, tasa, capital, now);
        plan.tipo = TipoPlan.PRESTAMO;
        plan.plazoMeses = plazoMeses;
        plan.colateral = colateral;
        return plan;
    }

    // ---------- Deposito ----------

    public MovimientoPlan depositar(BigDecimal importe, Instant now) {
        exigirTipo(TipoPlan.DEPOSITO, "depositar");
        exigirActivo("depositar");
        Importe.exigirPositivo(importe, "El importe");
        saldo = saldo.add(Importe.redondear(importe));
        return movimiento(TipoMovimiento.DEPOSITO, importe, now);
    }

    public MovimientoPlan retirar(BigDecimal importe, Instant now) {
        exigirTipo(TipoPlan.DEPOSITO, "retirar");
        exigirActivo("retirar");
        Importe.exigirPositivo(importe, "El importe");
        BigDecimal cantidad = Importe.redondear(importe);
        if (cantidad.compareTo(saldo) > 0) {
            throw new Conflicto("SALDO_INSUFICIENTE", "El saldo del plan es " + saldo + " " + moneda);
        }
        saldo = saldo.subtract(cantidad);
        if (saldo.compareTo(Importe.cero()) == 0) {
            estado = EstadoPlan.CERRADO;
        }
        return movimiento(TipoMovimiento.RETIRO, cantidad, now);
    }

    /**
     * Devenga el interes simple de los dias transcurridos desde el ultimo devengo. Se
     * llama de forma explicita: el reloj se inyecta y el resultado es reproducible.
     *
     * @return el movimiento de interes, o vacio si no ha pasado ni un dia o el interes
     *         redondea a cero
     */
    public Optional<MovimientoPlan> devengarInteres(Instant now) {
        exigirTipo(TipoPlan.DEPOSITO, "devengar interes");
        exigirActivo("devengar interes");
        long dias = Duration.between(ultimoDevengo, now).toDays();
        if (dias <= 0) {
            return Optional.empty();
        }
        ultimoDevengo = now;
        BigDecimal interes = new Tasa(tasaAnual).interes(saldo, dias);
        if (interes.compareTo(Importe.cero()) <= 0) {
            return Optional.empty();
        }
        saldo = saldo.add(interes);
        return Optional.of(movimiento(TipoMovimiento.INTERES, interes, now));
    }

    // ---------- Prestamo ----------

    /** Tabla de amortizacion del prestamo, con todas sus cuotas. */
    public List<Cuota> tablaAmortizacion() {
        exigirTipo(TipoPlan.PRESTAMO, "consultar la amortizacion");
        return TablaAmortizacion.francesa(capital, new Tasa(tasaAnual), plazoMeses);
    }

    /**
     * Paga la siguiente cuota. Devuelve dos movimientos: el interes y la amortizacion de
     * capital, que es lo que separa el coste del prestamo de lo que reduce la deuda.
     */
    public List<MovimientoPlan> pagarCuota(Instant now) {
        exigirTipo(TipoPlan.PRESTAMO, "pagar una cuota");
        exigirActivo("pagar una cuota");
        List<Cuota> tabla = tablaAmortizacion();
        if (cuotasPagadas >= tabla.size()) {
            throw new Conflicto("PRESTAMO_SALDADO", "No quedan cuotas por pagar");
        }
        Cuota cuota = tabla.get(cuotasPagadas);
        cuotasPagadas++;
        saldo = cuota.saldo();
        if (saldo.compareTo(Importe.cero()) == 0) {
            estado = EstadoPlan.CERRADO;
        }
        return List.of(movimiento(TipoMovimiento.INTERES, cuota.interes(), now),
                movimiento(TipoMovimiento.AMORTIZACION, cuota.amortizacion(), now));
    }

    /** El precio del colateral lo fija el mercado: al caer, el prestamo puede volverse liquidable. */
    public void actualizarPrecioColateral(BigDecimal precio, Instant now) {
        exigirTipo(TipoPlan.PRESTAMO, "actualizar el precio del colateral");
        exigirActivo("actualizar el precio del colateral");
        colateral = colateral.conPrecio(precio);
        updatedAt = now;
    }

    /**
     * Liquida el prestamo: quien liquida paga la deuda y se lleva colateral por su valor
     * mas la bonificacion; el prestatario recupera el resto. Solo se puede si el factor
     * de salud es menor que 1.
     */
    public Liquidacion liquidar(Instant now) {
        exigirTipo(TipoPlan.PRESTAMO, "liquidar");
        exigirActivo("liquidar");
        if (!esLiquidable()) {
            throw new Conflicto("NO_LIQUIDABLE", "El factor de salud es 1 o mayor: el prestamo no se puede liquidar");
        }
        BigDecimal deuda = saldo;
        BigDecimal tomado = colateral.cantidadTomada(deuda);
        colateral = colateral.menos(tomado);
        saldo = Importe.cero();
        estado = EstadoPlan.LIQUIDADO;
        return new Liquidacion(deuda, tomado, colateral.cantidad(), movimiento(TipoMovimiento.LIQUIDACION, deuda, now));
    }

    /** Factor de salud del prestamo; null en un deposito o si no hay deuda. */
    public BigDecimal factorDeSalud() {
        if (colateral == null || saldo.compareTo(Importe.cero()) == 0) {
            return null;
        }
        return colateral.factorDeSalud(saldo);
    }

    public boolean esLiquidable() {
        return colateral != null && colateral.esLiquidable(saldo);
    }

    // ---------- Reglas ----------

    private void exigirTipo(TipoPlan esperado, String operacion) {
        if (tipo != esperado) {
            throw new Conflicto("TIPO_NO_ADMITIDO",
                    "No se puede " + operacion + " en un plan de tipo " + tipo);
        }
    }

    private void exigirActivo(String operacion) {
        if (estado != EstadoPlan.ACTIVO) {
            throw new Conflicto("PLAN_CERRADO", "No se puede " + operacion + ": el plan esta " + estado);
        }
    }

    private MovimientoPlan movimiento(TipoMovimiento tipoMovimiento, BigDecimal importe, Instant now) {
        updatedAt = now;
        return new MovimientoPlan(id, tipoMovimiento, importe, saldo, now);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoPlan getTipo() {
        return tipo;
    }

    public String getMoneda() {
        return moneda;
    }

    public Tasa getTasa() {
        return new Tasa(tasaAnual);
    }

    public BigDecimal getCapital() {
        return capital;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public EstadoPlan getEstado() {
        return estado;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public Colateral getColateral() {
        return colateral;
    }

    public int getCuotasPagadas() {
        return cuotasPagadas;
    }

    public Instant getUltimoDevengo() {
        return ultimoDevengo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
