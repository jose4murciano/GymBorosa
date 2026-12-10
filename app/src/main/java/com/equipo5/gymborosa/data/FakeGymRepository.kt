package com.equipo5.gymborosa.data

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Implementación simulada de [GymRepository] con datos en memoria (HU-01).
 *
 * Simula la API REST aplicando las MISMAS reglas de negocio que luego
 * aplicará el servidor, para poder maquetar y probar la UI sin backend:
 *  - reservar descuenta 1 sesión del bono (si es de sesiones),
 *  - no permite reservar dos veces la misma clase (duplicada),
 *  - no permite reservar sin sesiones o con la clase completa,
 *  - cancelar (> 2 h antes) devuelve la sesión al bono,
 *  - el QR es de un solo uso y caduca a los 5 minutos.
 *
 * El reloj ([ahora]) se inyecta para que en los tests unitarios el
 * plazo de cancelación y la caducidad del QR sean deterministas.
 */
class FakeGymRepository(
    private val usuarios: MutableList<Usuario> = usuariosSemilla().toMutableList(),
    val bonos: MutableList<Bono> = mutableListOf(bonoSemilla()),
    private val clases: List<Clase> = clasesSemilla(),
    private val ahora: () -> LocalDateTime = { LocalDateTime.now() }
) : GymRepository {

    override var usuarioActual: Usuario? = null
        private set

    private val reservas: MutableList<Reserva> = reservasSemilla()
    private var siguienteReservaId: Int = (reservas.maxOfOrNull { it.id } ?: 0) + 1

    /** Códigos QR pendientes de validar -> hora de caducidad. */
    private val qrPendientes = mutableMapOf<String, LocalDateTime>()
    private var contadorQr = 0

    // ------------------------------------------------------------ Sesión

    override fun login(email: String, password: String): Usuario? {
        // En el mock la contraseña se compara tal cual; en la API (HU-10)
        // el servidor comprobará el hash y emitirá un JWT.
        val usuario = usuarios.firstOrNull {
            it.activo && it.email.equals(email.trim(), ignoreCase = true) && it.password == password
        }
        usuarioActual = usuario
        return usuario
    }

    override fun logout() {
        usuarioActual = null
    }

    // --------------------------------------------------------- Registro

    override fun registrar(nombre: String, email: String, password: String): Usuario? {
        val correo = email.trim()
        // En la API real (HU-10) la unicidad del correo la garantiza la BD.
        if (usuarios.any { it.email.equals(correo, ignoreCase = true) }) return null

        val usuario = Usuario(
            id = (usuarios.maxOfOrNull { it.id } ?: 0) + 1,
            nombre = nombre.trim(),
            email = correo,
            password = password // solo mock: en el servidor irá con hash
        )
        usuarios += usuario
        return usuario
    }

    // ------------------------------------------------------------ Clases

    override fun obtenerClases(): List<Clase> = clases

    override fun obtenerClasesPorActividad(actividad: String): List<Clase> =
        clases.filter { it.actividad.equals(actividad, ignoreCase = true) }

    override fun plazasLibres(claseId: Int): Int {
        val clase = clases.firstOrNull { it.id == claseId } ?: return 0
        val ocupadas = reservas.count { it.claseId == claseId && it.estado == EstadoReserva.ACTIVA }
        return (clase.plazasMaximas - ocupadas).coerceAtLeast(0)
    }

    // ------------------------------------------------------------- Bono

    override fun obtenerBono(): Bono? {
        val usuario = usuarioActual ?: return null
        return bonos.firstOrNull { it.usuarioId == usuario.id && it.estado == EstadoBono.ACTIVO }
    }

    // ---------------------------------------------------------- Reservas

    override fun reservar(claseId: Int): ResultadoReserva {
        val usuario = usuarioActual ?: return ResultadoReserva(error = ErrorReserva.SIN_SESION)
        if (clases.none { it.id == claseId }) {
            return ResultadoReserva(error = ErrorReserva.CLASE_NO_EXISTE)
        }
        val duplicada = reservas.any {
            it.usuarioId == usuario.id && it.claseId == claseId && it.estado == EstadoReserva.ACTIVA
        }
        if (duplicada) return ResultadoReserva(error = ErrorReserva.DUPLICADA)

        if (plazasLibres(claseId) <= 0) {
            return ResultadoReserva(error = ErrorReserva.CLASE_COMPLETA)
        }

        val bono = obtenerBono()
        when {
            bono == null -> return ResultadoReserva(error = ErrorReserva.SIN_SESIONES)
            bono.tipo == TipoBono.SESIONES &&
                ahora().toLocalDate().isAfter(LocalDate.parse(bono.fechaCaducidad)) ->
                return ResultadoReserva(error = ErrorReserva.BONO_CADUCADO)
            bono.tipo == TipoBono.SESIONES && bono.sesionesRestantes <= 0 ->
                return ResultadoReserva(error = ErrorReserva.SIN_SESIONES)
        }

        val reserva = Reserva(
            id = siguienteReservaId++,
            usuarioId = usuario.id,
            claseId = claseId,
            bonoId = bono?.id,
            estado = EstadoReserva.ACTIVA,
            fechaReserva = ahora().toString()
        )
        reservas += reserva

        // Si el bono es de sesiones, consume 1 sesión.
        if (bono.tipo == TipoBono.SESIONES) {
            val indice = bonos.indexOfFirst { it.id == bono.id }
            bonos[indice] = bono.copy(sesionesRestantes = bono.sesionesRestantes - 1)
        }

        return ResultadoReserva(reserva = reserva)
    }

    override fun cancelar(reservaId: Int): Boolean {
        val usuario = usuarioActual ?: return false
        val indice = reservas.indexOfFirst {
            it.id == reservaId && it.usuarioId == usuario.id && it.estado == EstadoReserva.ACTIVA
        }
        if (indice < 0) return false

        val reserva = reservas[indice]
        val clase = clases.firstOrNull { it.id == reserva.claseId } ?: return false
        val inicio = LocalDateTime.parse(clase.fechaHora)
        val faltanHoras = java.time.Duration.between(ahora(), inicio).toHours()
        if (faltanHoras < 2) return false // plazo mínimo de cancelación: 2 h

        reservas[indice] = reserva.copy(estado = EstadoReserva.CANCELADA)

        // Devuelve la sesión al bono si la reserva la había consumido.
        val bonoId = reserva.bonoId ?: return true
        val indiceBono = bonos.indexOfFirst { it.id == bonoId }
        if (indiceBono >= 0) {
            val bono = bonos[indiceBono]
            if (bono.tipo == TipoBono.SESIONES && bono.sesionesRestantes < bono.sesionesTotales) {
                bonos[indiceBono] = bono.copy(sesionesRestantes = bono.sesionesRestantes + 1)
            }
        }
        return true
    }

    override fun misReservas(): List<Reserva> {
        val usuario = usuarioActual ?: return emptyList()
        return reservas.filter { it.usuarioId == usuario.id }
    }

    // ---------------------------------------------------------------- QR

    override fun generarCodigoQr(): String {
        val usuario = usuarioActual ?: return ""
        contadorQr++
        // Mock determinista: en la API real el código será un token
        // firmado por el servidor con caducidad corta (HU-08/HU-13).
        val codigo = "BOROSA-${usuario.id}-${contadorQr.toString().padStart(4, '0')}"
        qrPendientes[codigo] = ahora().plusMinutes(5)
        return codigo
    }

    override fun validarQr(codigo: String): Boolean {
        val caduca = qrPendientes.remove(codigo) ?: return false // falso o ya consumido
        return !ahora().isAfter(caduca)
    }

    // ---------------------------------------------------- Datos de semilla

    companion object {
        fun usuariosSemilla(): List<Usuario> = listOf(
            Usuario(
                id = 1,
                nombre = "José María Murciano Jurado",
                email = "jose4murciano@gmail.com",
                password = "borosa2026" // solo mock (demo)
            )
        )

        fun bonoSemilla(): Bono = Bono(
            id = 1,
            usuarioId = 1,
            tipo = TipoBono.SESIONES,
            sesionesTotales = 12,
            sesionesRestantes = 8,
            precio = 60.0,
            fechaCaducidad = "2026-12-31",
            estado = EstadoBono.ACTIVO
        )

        fun clasesSemilla(): List<Clase> = listOf(
            Clase(1, "CrossFit", "Lucía", "2026-12-10T18:00", 60, "Sala 1", 20),
            Clase(2, "Yoga", "Ana", "2026-12-10T19:00", 45, "Sala 2", 20),
            Clase(3, "Pilates", "Marco", "2026-12-10T20:00", 45, "Sala 1", 2),
            Clase(4, "Spinning", "Lucía", "2026-12-11T09:00", 45, "Sala 3", 15)
        )

        /**
         * Reservas ACTIVAS de otros socios (ids 100+) para que las plazas
         * libres sean realistas: CrossFit 17/20, Yoga 5/20, Pilates 2/2, Spinning 4/15.
         */
        fun reservasSemilla(): MutableList<Reserva> {
            val reservas = mutableListOf<Reserva>()
            var id = 1
            fun ocupacion(claseId: Int, cantidad: Int) {
                repeat(cantidad) { i ->
                    reservas += Reserva(
                        id = id++,
                        usuarioId = 100 + i,
                        claseId = claseId,
                        bonoId = null,
                        estado = EstadoReserva.ACTIVA,
                        fechaReserva = "2026-12-08T10:00"
                    )
                }
            }
            ocupacion(claseId = 1, cantidad = 17)
            ocupacion(claseId = 2, cantidad = 5)
            ocupacion(claseId = 3, cantidad = 2)
            ocupacion(claseId = 4, cantidad = 4)
            return reservas
        }
    }
}
