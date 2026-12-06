package com.redesblockchain.modules.savings.api;

import com.redesblockchain.config.OpenApiConfig;
import com.redesblockchain.modules.savings.application.CuotaDto;
import com.redesblockchain.modules.savings.application.DepositoRequest;
import com.redesblockchain.modules.savings.application.ImporteRequest;
import com.redesblockchain.modules.savings.application.MovimientoDto;
import com.redesblockchain.modules.savings.application.PlanDto;
import com.redesblockchain.modules.savings.application.PrecioRequest;
import com.redesblockchain.modules.savings.application.PrestamoRequest;
import com.redesblockchain.modules.savings.application.SavingsService;
import com.redesblockchain.modules.users.application.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * API del modulo savings: depositos y prestamos con su colateral. Es un modelo de
 * dominio, sin integracion con la cadena. Solo el ADMIN opera planes.
 */
@RestController
@RequestMapping("/api/v1/savings")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_SESION)
@Validated
@Tag(name = "Savings")
public class SavingsController {

    private final SavingsService savings;

    public SavingsController(SavingsService savings) {
        this.savings = savings;
    }

    @GetMapping("/planes")
    @Operation(summary = "Listar los planes de ahorro y préstamo")
    public List<PlanDto> listar() {
        return savings.listar();
    }

    @GetMapping("/planes/{id}")
    @Operation(summary = "Obtener un plan")
    public PlanDto obtener(@PathVariable @Positive Long id) {
        return savings.obtener(id);
    }

    @GetMapping("/planes/{id}/movimientos")
    @Operation(summary = "Extracto de un plan en orden cronológico")
    public List<MovimientoDto> movimientos(@PathVariable @Positive Long id) {
        return savings.movimientos(id);
    }

    @GetMapping("/planes/{id}/amortizacion")
    @Operation(summary = "Tabla de amortización de un préstamo",
            description = "Sistema francés: cuota constante, interés sobre el saldo pendiente.")
    public List<CuotaDto> amortizacion(@PathVariable @Positive Long id) {
        return savings.amortizacion(id);
    }

    @PostMapping("/depositos")
    @Operation(summary = "Abrir un depósito con un importe inicial")
    public ResponseEntity<PlanDto> crearDeposito(@Valid @RequestBody DepositoRequest datos,
                                                 @AuthenticationPrincipal UsuarioAutenticado actor) {
        PlanDto creado = savings.crearDeposito(datos, actor.getId());
        return ResponseEntity.created(ubicacion(creado.id())).body(creado);
    }

    @PostMapping("/prestamos")
    @Operation(summary = "Pedir un préstamo con su colateral")
    public ResponseEntity<PlanDto> crearPrestamo(@Valid @RequestBody PrestamoRequest datos,
                                                 @AuthenticationPrincipal UsuarioAutenticado actor) {
        PlanDto creado = savings.crearPrestamo(datos, actor.getId());
        return ResponseEntity.created(ubicacion(creado.id())).body(creado);
    }

    @PostMapping("/planes/{id}/depositos")
    @Operation(summary = "Ingresar dinero en un depósito")
    public PlanDto depositar(@PathVariable @Positive Long id, @Valid @RequestBody ImporteRequest datos,
                             @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.depositar(id, datos, actor.getId());
    }

    @PostMapping("/planes/{id}/retiros")
    @Operation(summary = "Retirar dinero de un depósito")
    public PlanDto retirar(@PathVariable @Positive Long id, @Valid @RequestBody ImporteRequest datos,
                           @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.retirar(id, datos, actor.getId());
    }

    @PostMapping("/planes/{id}/intereses")
    @Operation(summary = "Devengar el interés pendiente de un depósito",
            description = "Interés simple por los días transcurridos desde el último devengo.")
    public PlanDto devengarInteres(@PathVariable @Positive Long id,
                                   @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.devengarInteres(id, actor.getId());
    }

    @PostMapping("/planes/{id}/cuotas")
    @Operation(summary = "Pagar la siguiente cuota de un préstamo")
    public PlanDto pagarCuota(@PathVariable @Positive Long id,
                              @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.pagarCuota(id, actor.getId());
    }

    @PutMapping("/planes/{id}/colateral/precio")
    @Operation(summary = "Actualizar el precio de mercado del colateral")
    public PlanDto actualizarPrecio(@PathVariable @Positive Long id, @Valid @RequestBody PrecioRequest datos,
                                    @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.actualizarPrecio(id, datos, actor.getId());
    }

    @PostMapping("/planes/{id}/liquidacion")
    @Operation(summary = "Liquidar un préstamo cuyo factor de salud es menor que 1",
            description = "La deuda queda saldada con el colateral; el prestatario recupera el sobrante.")
    public PlanDto liquidar(@PathVariable @Positive Long id,
                            @AuthenticationPrincipal UsuarioAutenticado actor) {
        return savings.liquidar(id, actor.getId());
    }

    private static URI ubicacion(Long id) {
        return UriComponentsBuilder.fromPath("/api/v1/savings/planes/{id}").buildAndExpand(id).toUri();
    }
}
