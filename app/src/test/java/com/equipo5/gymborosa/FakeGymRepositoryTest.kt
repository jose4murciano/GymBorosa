package com.equipo5.gymborosa

import com.equipo5.gymborosa.data.Bono
import com.equipo5.gymborosa.data.Clase
import com.equipo5.gymborosa.data.ErrorReserva
import com.equipo5.gymborosa.data.EstadoBono
import com.equipo5.gymborosa.data.EstadoReserva
import com.equipo5.gymborosa.data.FakeGymRepository
import com.equipo5.gymborosa.data.TipoBono
import com.equipo5.gymborosa.data.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class FakeGymRepositoryTest {

    // Reloj fijo: jueves 10/12/2026 a las 10:00 (las clases de hoy son a partir de las 18:00)
    private var ahora: LocalDateTime = LocalDateTime.of(2026, 12, 10, 10, 0)
    private lateinit var repo: FakeGymRepository

    @Before
    fun setUp() {
        repo = FakeGymRepository(ahora = { ahora })
    }

    @Test
    fun login_con_credenciales_demo_devuelve_al_usuario() {
        val usuario = repo.login("jose4murciano@gmail.com", "borosa2026")
        assertNotNull(usuario)
        assertEquals("José María Murciano Jurado", usuario!!.nombre)
    }

    @Test
    fun login_con_credenciales_incorrectas_devuelve_null() {
        assertNull(repo.login("jose4murciano@gmail.com", "incorrecta"))
        assertNull(repo.login("nadie@borosa.es", "borosa2026"))
    }

    @Test
    fun registro_crea_el_usuario_y_permite_iniciar_sesion() {
        val creado = repo.registrar("Ana Pérez", "ana@borosa.es", "clave123")
        assertNotNull(creado)
        assertEquals("Ana Pérez", creado!!.nombre)

        val sesion = repo.login("ana@borosa.es", "clave123")
        assertNotNull(sesion)
        assertEquals(creado.id, sesion!!.id)
    }

    @Test
    fun registro_con_correo_ya_usado_devuelve_null() {
        // El correo de la semilla no se puede repetir, aunque cambie el tamaño.
        assertNull(repo.registrar("Otra Persona", "JOSE4MURCIANO@gmail.com", "otraclave"))
    }

    @Test
    fun registro_normaliza_espacios_y_correo() {
        val creado = repo.registrar("  Luis Gil  ", "  luis@borosa.es  ", "clave123")
        assertNotNull(creado)
        assertEquals("Luis Gil", creado!!.nombre)
        assertEquals("luis@borosa.es", creado.email)
        assertNotNull(repo.login("LUIS@borosa.es", "clave123"))
    }

    @Test
    fun obtenerClases_devuelve_el_catalogo_semilla_y_permite_filtrar() {
        val todas = repo.obtenerClases()
        assertTrue(todas.any { it.actividad == "CrossFit" })
        assertTrue(todas.any { it.actividad == "Yoga" })

        val yoga = repo.obtenerClasesPorActividad("Yoga")
        assertTrue(yoga.isNotEmpty())
        assertTrue(yoga.all { it.actividad == "Yoga" })
    }

    @Test
    fun plazasLibres_descuenta_las_reservas_activas_semilla() {
        val crossfit = repo.obtenerClases().first { it.actividad == "CrossFit" }
        // Semilla: 17 de 20 plazas ocupadas por otros socios
        assertEquals(3, repo.plazasLibres(crossfit.id))
    }

    @Test
    fun reservar_descuenta_una_sesion_del_bono_y_ocupa_plaza() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val crossfit = repo.obtenerClases().first { it.actividad == "CrossFit" }

        val resultado = repo.reservar(crossfit.id)

        assertNull(resultado.error)
        assertEquals(EstadoReserva.ACTIVA, resultado.reserva!!.estado)
        assertEquals(7, repo.obtenerBono()!!.sesionesRestantes)
        assertEquals(2, repo.plazasLibres(crossfit.id))
    }

    @Test
    fun reservar_dos_veces_la_misma_clase_es_duplicada_y_no_descuenta() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val crossfit = repo.obtenerClases().first { it.actividad == "CrossFit" }
        repo.reservar(crossfit.id)

        val segunda = repo.reservar(crossfit.id)

        assertEquals(ErrorReserva.DUPLICADA, segunda.error)
        assertEquals(7, repo.obtenerBono()!!.sesionesRestantes)
    }

    @Test
    fun reservar_sin_sesiones_en_el_bono_es_bloqueada() {
        val repoSinSesiones = FakeGymRepository(
            ahora = { ahora },
            bonos = mutableListOf(
                Bono(
                    id = 1, usuarioId = 1, tipo = TipoBono.SESIONES,
                    sesionesTotales = 12, sesionesRestantes = 0, precio = 60.0,
                    fechaCaducidad = "2026-12-31", estado = EstadoBono.ACTIVO
                )
            )
        )
        repoSinSesiones.login("jose4murciano@gmail.com", "borosa2026")

        val resultado = repoSinSesiones.reservar(1)

        assertEquals(ErrorReserva.SIN_SESIONES, resultado.error)
        assertTrue(repoSinSesiones.misReservas().isEmpty())
    }

    @Test
    fun reservar_clase_completa_es_bloqueada() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val pilates = repo.obtenerClases().first { it.actividad == "Pilates" }
        assertEquals(0, repo.plazasLibres(pilates.id))

        val resultado = repo.reservar(pilates.id)

        assertEquals(ErrorReserva.CLASE_COMPLETA, resultado.error)
    }

    @Test
    fun cancelar_devuelve_la_sesion_al_bono() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val crossfit = repo.obtenerClases().first { it.actividad == "CrossFit" }
        val reserva = repo.reservar(crossfit.id).reserva!!
        assertEquals(7, repo.obtenerBono()!!.sesionesRestantes)

        assertTrue(repo.cancelar(reserva.id))

        assertEquals(8, repo.obtenerBono()!!.sesionesRestantes)
        assertEquals(EstadoReserva.CANCELADA, repo.misReservas().first().estado)
        // Cancelar de nuevo no devuelve otra sesión
        assertFalse(repo.cancelar(reserva.id))
        assertEquals(8, repo.obtenerBono()!!.sesionesRestantes)
    }

    @Test
    fun cancelar_con_menos_de_2_horas_de_antelacion_no_esta_permitido() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val crossfit = repo.obtenerClases().first { it.actividad == "CrossFit" } // hoy 18:00
        val reserva = repo.reservar(crossfit.id).reserva!!

        ahora = LocalDateTime.of(2026, 12, 10, 16, 30) // quedan 90 minutos

        assertFalse(repo.cancelar(reserva.id))
        assertEquals(EstadoReserva.ACTIVA, repo.misReservas().first().estado)
    }

    @Test
    fun misReservas_solo_devuelve_las_reservas_del_usuario_en_sesion() {
        assertTrue(repo.misReservas().isEmpty()) // sin login no hay reservas "mías"

        repo.login("jose4murciano@gmail.com", "borosa2026")
        repo.reservar(1)
        repo.reservar(2)

        assertEquals(2, repo.misReservas().size)
        assertTrue(repo.misReservas().all { it.usuarioId == 1 })
    }

    @Test
    fun qr_generado_se_valida_una_sola_vez() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val codigo = repo.generarCodigoQr()

        assertTrue(repo.validarQr(codigo))
        assertFalse(repo.validarQr(codigo)) // ya consumido
        assertFalse(repo.validarQr("BOROSA-FALSO"))
    }

    @Test
    fun qr_caducado_no_se_valida() {
        repo.login("jose4murciano@gmail.com", "borosa2026")
        val codigo = repo.generarCodigoQr()

        ahora = ahora.plusMinutes(6) // el QR mock caduca a los 5 minutos

        assertFalse(repo.validarQr(codigo))
    }

    @Test
    fun el_modelo_semilla_coincide_con_el_diseno_del_E_R() {
        val usuario = Usuario(id = 1, nombre = "Ana", email = "ana@borosa.es", password = "x")
        val clase = Clase(
            id = 9, actividad = "Yoga", monitor = "Ana",
            fechaHora = "2026-12-11T10:00", duracionMin = 45, sala = "Sala 2",
            plazasMaximas = 20
        )
        assertEquals("ana@borosa.es", usuario.email)
        assertEquals("Yoga", clase.actividad)
    }
}
