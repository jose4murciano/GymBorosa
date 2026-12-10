package com.equipo5.gymborosa.data

/**
 * Contrato de datos de la app (HU-01).
 *
 * Las vistas solo conocen esta interfaz. En el Hito 2 la implementa
 * [FakeGymRepository] con datos simulados en memoria; en el Hito 3/4
 * (HU-18) se sustituirá por un repositorio HTTP contra la API REST
 * sin cambiar ni una pantalla.
 *
 * Cada función anticipa un endpoint de la API: login, obtenerClases,
 * reservar, cancelar, obtenerBono y validarQr serán las llamadas
 * que haga el repositorio real en el Hito 3.
 */
interface GymRepository {

    /** Usuario con sesión iniciada, o null si no hay login. */
    val usuarioActual: Usuario?

    /** Devuelve el usuario si las credenciales son válidas; null si no. */
    fun login(email: String, password: String): Usuario?

    /**
     * Da de alta un socio nuevo (HU-19 en su versión simulada).
     * Devuelve el usuario creado o null si el correo ya está registrado.
     */
    fun registrar(nombre: String, email: String, password: String): Usuario?

    fun logout()

    fun obtenerClases(): List<Clase>

    fun obtenerClasesPorActividad(actividad: String): List<Clase>

    /** Plazas libres = plazas máximas menos reservas ACTIVAS en este momento. */
    fun plazasLibres(claseId: Int): Int

    /** Bono activo del usuario en sesión (para HU-06: sesiones restantes). */
    fun obtenerBono(): Bono?

    /**
     * Reserva una plaza aplicando las reglas de negocio:
     * sesión iniciada, sin duplicar, con plazas libres y con sesiones
     * disponibles en el bono (si es de sesiones). Descuenta 1 sesión.
     */
    fun reservar(claseId: Int): ResultadoReserva

    /**
     * Cancela una reserva ACTIVA si falta más de 2 h para la clase
     * y devuelve la sesión al bono. Devuelve false si no se puede cancelar.
     */
    fun cancelar(reservaId: Int): Boolean

    /** Reservas del usuario en sesión (pantalla "Mis reservas", HU-07). */
    fun misReservas(): List<Reserva>

    /** Código QR dinámico del usuario en sesión (mock, HU-08). */
    fun generarCodigoQr(): String

    /** Valida un QR una sola vez: true solo si existe, no caducó y no fue consumido. */
    fun validarQr(codigo: String): Boolean
}
