package com.equipo5.gymborosa.data

/**
 * Instancia única del repositorio para toda la app (HU-01).
 *
 * Las pantallas comparten el mismo [GymRepository] para que los datos
 * sobrevivan al cambio de Activity (por ejemplo, un socio registrado en
 * `RegisterActivity` puede iniciar sesión después en `LoginActivity`).
 * En el Hito 3 se cambiará aquí el fake por el repositorio HTTP.
 */
object Repositorio {
    val gym: GymRepository by lazy { FakeGymRepository() }
}
