package com.equipo5.gymborosa.data

/**
 * Modelos de datos del dominio (HU-00).
 *
 * Son la vista simplificada (DTOs del mock) del modelo relacional
 * aprobado en el Hito 1 (ver el apartado 3.1 de la memoria):
 *  - [Usuario]  <- `usuarios` (+ enum en lugar de la tabla `roles`)
 *  - [Bono]     <- `bonos` + `usuario_bonos` del usuario en sesión
 *  - [Clase]    <- `clases` + `horarios` + fecha de la sesión (una ocurrencia)
 *  - [Reserva]  <- `reservas` (con `claseId` en lugar de `horarioId`)
 *  - [Pago]     <- `pagos`
 * `codigos_qr`/`asistencias` se simulan en memoria en [FakeGymRepository]
 * y `compras_equipamiento`/`mensajes` serán HU-21/HU-20.
 *
 * Nota (seguridad): [Usuario.password] solo existe así en el mock. En la
 * API real nunca viajará ni se almacenará en texto plano: el servidor
 * guardará un hash y entregará un JWT (HU-10).
 */

enum class RolUsuario { CLIENTE, ADMIN }

enum class TipoBono { MENSUAL, SESIONES }

enum class EstadoBono { ACTIVO, CADUCADO, AGOTADO }

enum class EstadoReserva { ACTIVA, CANCELADA, ASISTIDA }

enum class EstadoPago { PENDIENTE, VALIDADO, RECHAZADO }

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val password: String, // SOLO mock: en la API será password_hash en servidor
    val rol: RolUsuario = RolUsuario.CLIENTE,
    val activo: Boolean = true
)

data class Bono(
    val id: Int,
    val usuarioId: Int,
    val tipo: TipoBono,
    val sesionesTotales: Int,
    val sesionesRestantes: Int,
    val precio: Double,
    /** Fecha ISO `yyyy-MM-dd`. */
    val fechaCaducidad: String,
    val estado: EstadoBono = EstadoBono.ACTIVO
)

data class Clase(
    val id: Int,
    val actividad: String,
    val monitor: String,
    /** Fecha y hora ISO, p. ej. `2026-12-10T18:00`. */
    val fechaHora: String,
    val duracionMin: Int,
    val sala: String,
    val plazasMaximas: Int
)

data class Reserva(
    val id: Int,
    val usuarioId: Int,
    val claseId: Int,
    /** Null si el socio tiene bono mensual (no consume sesiones). */
    val bonoId: Int? = null,
    val estado: EstadoReserva = EstadoReserva.ACTIVA,
    /** Fecha y hora ISO en que se hizo la reserva. */
    val fechaReserva: String
)

data class Pago(
    val id: Int,
    val usuarioId: Int,
    val bonoId: Int,
    val importe: Double,
    /** Pago simulado: sin pasarela real (fuera de alcance en esta versión). */
    val metodo: String = "BIZUM_SIMULADO",
    val estado: EstadoPago = EstadoPago.PENDIENTE,
    val fecha: String
)

/** Motivos por los que una reserva puede fallar (se muestran como alerta en la UI). */
enum class ErrorReserva {
    SIN_SESION,
    CLASE_NO_EXISTE,
    DUPLICADA,
    CLASE_COMPLETA,
    SIN_SESIONES,
    BONO_CADUCADO
}

/** Resultado de intentar reservar: o hay reserva creada, o hay un [error] que mostrar. */
data class ResultadoReserva(
    val reserva: Reserva? = null,
    val error: ErrorReserva? = null
)
