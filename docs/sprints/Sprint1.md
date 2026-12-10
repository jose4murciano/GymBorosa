# Seguimiento del Sprint 1

## 1. Datos generales

- **Sprint:** Sprint 1 — análisis del Hito 2 y arranque de la app Android
- **Fechas:** del 03/12/2026 al 10/12/2026
- **Trabajamos en:** la app Android (`GymBorosa`) y la documentación de `/docs`
- **Equipo:**
  - José María Murciano Jurado — proyecto Android e interfaz de login
  - Juan Quero Pérez — modelos, repositorio simulado y pruebas
  - Juan Román Castillo González — análisis (casos de uso, E/R y pantallas), README y Sprint 1

## 2. Sprint backlog

Objetivo: cerrar el análisis del Hito 2 (casos de uso, E/R, pantallas en Figma y
backlog) y dejar la app empezada con el login funcionando contra el
`FakeGymRepository`, con los modelos y las reglas de reserva probadas.

| ID | Tarea | Responsable | SP | Depende de | Estado |
|---|---|---|---|---|---|
| HU-00 | Modelos de datos y DTOs | Juan Quero | 2 | — | Hecha |
| HU-01 | `GymRepository` + `FakeGymRepository` con datos de prueba | Juan Quero | 3 | HU-00 | Hecha |
| HU-02 | Login en Android usando el repositorio | José María (interfaz) y Juan Quero (repositorio) | 3 | HU-01 | Hecha |
| HU-03 | Navegación base de la app | José María | 3 | HU-01 | Pendiente |
| HU-04 | Pantalla de clases con filtros y plazas libres | Juan Quero | 5 | HU-01, HU-03 | Pendiente |

Apunte: en el Hito 1 pusimos Jetpack Compose en la planificación, pero el login
de `GymBorosa` está hecho con Activities (Views/XML) y para este hito solo nos
pidieron esa pantalla. Lo dejamos así y el repositorio sirve igual para cuando
se haga el resto.

## 3. Diario de trabajo

- **03/12/2026**: José María creó el proyecto `GymBorosa` y la pantalla de login
  (validación del correo, mostrar/ocultar contraseña, «recuérdame» y la pantalla
  de bienvenida al entrar).
- **03–10/12/2026**: entre los tres hicimos el análisis del 3.1: Juan Quero se
  encargó del backlog, los casos de uso y el repositorio simulado, y Juan Román
  del E/R, las pantallas y la redacción de este Sprint 1. Después HU-00/HU-01/
  HU-02: modelos, repositorio y tests (Juan Quero) y conexión del login con el
  repositorio (José María y Juan Quero). Juan Román actualizó además el README
  del repositorio. También adelantamos el alta de socio (HU-19) con una pantalla
  de registro conectada al repositorio simulado. No llegó a tiempo la navegación
  ni las pantallas de clases y reservas (HU-03, HU-04 y HU-05), que quedan para
  el siguiente sprint; como el repositorio ya está probado, solo faltará hacer
  la interfaz.

## 4. Pruebas y seguridad

Hicimos los tests unitarios del `FakeGymRepository` (JUnit). Cubren: login
válido y contraseña incorrecta, alta de socio (correo duplicado y normalización
del correo), reservar gastando una sesión, intentar reservar dos veces la misma
clase, reservar sin sesiones, clase completa, cancelar devolviendo la sesión,
cancelar con menos de 2 horas (no se puede) y el QR que solo vale una vez y
caduca a los 5 minutos. Son 17 tests y pasan, además del `ExampleUnitTest`.
También ejecutamos `assembleDebug` y generó el APK.

En cuanto a seguridad, de momento el login comprueba el formato del correo y no
deja entrar sin sesión. El usuario de prueba está en los datos semilla del fake
—esto es provisional mientras no haya API—; en el Hito 3 lo quitaremos y las
contraseñas irán con hash en el servidor con JWT, como pusimos en el 2.5.

## 5. Problemas que tuvimos

| Problema | Qué hicimos |
|---|---|
| El `AndroidManifest.xml` tenía dos actividades como LAUNCHER y `MainActivity` repetida, y el proyecto no compilaba | Lo corregimos: solo el login abre la app y la pantalla principal solo aparece después de iniciar sesión. Con eso ya compila y genera el APK |
| Al principio hicimos un E/R simplificado que no coincidía con el del Hito 1 (faltaban `horarios`, `usuario_bonos`, `mensajes`, `compras_equipamiento`…) | Pusimos el diagrama del Hito 1 como el bueno en el 3.1 y dejamos una tabla explicando cómo se simplifica en los modelos del mock |
| La planificación del Hito 1 hablaba de Compose y la app va con Views/XML | Lo apuntamos como desviación en este sprint; el repositorio no depende de la interfaz |
| La app compilaba pero al abrirla se cerraba sola: el paquete de las clases era `com.equipo5.gimnasio` y el Manifest y el `build.gradle` usaban `com.equipo5.gymborosa` | Cambiamos el paquete de todas las clases y del `data/` a `com.equipo5.gymborosa`, que es el que ya usaba el proyecto. Lo probamos en el emulador instalando el APK y entrando con el usuario de prueba |

## 6. Entregables

- Este documento y la plantilla del sprint rellenada.
- El [apartado 3.1 completo](../3.1_Documentacion_Analisis_Hito2.md), con el
  E/R del Hito 1 y el diseño de pantallas en Figma:
  https://www.figma.com/design/Kv3FfnZLYRRWRIG5FiGqHo/Sin-t%C3%ADtulo?node-id=0-1&t=XIblCnSIXWcMsSeF-1
- El código de `data/` (`Models.kt`, `GymRepository.kt`, `FakeGymRepository.kt`),
  el login conectado y los tests.

Repositorio: https://github.com/jose4murciano/GymBorosa.git (el del equipo sigue
siendo https://github.com/jose4murciano/GimnasioEquipo5.git).

Para el siguiente sprint: HU-03 (navegación base), HU-04 (pantalla de clases) y
HU-05 (reservar/cancelar desde la interfaz), usando el repositorio que ya está
hecho.
