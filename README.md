# Borosa Fitness Club

Proyecto de 2.º DAM (IES Virgen del Carmen, Jaén) para gestionar un gimnasio:
los socios reservan clases desde el móvil, el personal gestiona socios, clases
y pagos desde una web, y una pantalla en la sala muestra la clase actual y el
aforo. Todo se conecta con una API REST.

Autores: José María Murciano Jurado, Juan Román Castillo González y
Juan Quero Pérez.

## Cómo está el proyecto ahora

Esto es lo que hay hecho y lo que falta, para no mezclarlo:

- **Hecho:** la app Android en `GymBorosa` con las pantallas de login y registro
  funcionando contra el `FakeGymRepository` (datos simulados), los modelos de
  datos y 17 tests unitarios del repositorio. El APK de debug se genera bien.
- **En diseño:** las pantallas están en Figma (ver enlaces abajo).
- **Pendiente:** el resto de pantallas de la app (clases, reservas, bono/QR…),
  la API REST con Spring Boot y las dos webs en React. Son el Hito 3.

En el Hito 1 pusimos Jetpack Compose para Android. El login que ya estaba hecho
usa Activities con XML, así que de momento va en Views; el repositorio
(`GymRepository`) no depende de la interfaz y sirve igual en cuanto se haga el
resto de pantallas.

## Estructura del repo

- `app/` — la aplicación Android (Kotlin).
- `docs/` — la documentación: el apartado 3.1 del Hito 2 y el Sprint 1.

## Probar la app

Ábrelo en Android Studio y ejecútalo en un emulador o en el móvil. Para entrar
usa el usuario de prueba que trae el repositorio simulado:

- Correo: `jose4murciano@gmail.com`
- Contraseña: `borosa2026`

También se puede comprobar desde terminal:

```bash
sh gradlew testDebugUnitTest assembleDebug
```

## El plan del proyecto

La idea sigue siendo la del Hito 1 (apartados 1 y 2 de la memoria):

- App Android para los socios: registro y login, clases y reservas, bono,
  pagos simulados (efectivo/Bizum, sin pasarela real), área social, tienda de
  equipamiento y QR de acceso.
- Web de administración: socios, clases y horarios, bonos y validación de
  pagos.
- Web de sala: clase actual, asistentes acreditados y aforo en tiempo real.
- API REST con Spring Boot, base de datos relacional y JWT.

Fuera de alcance en esta versión: la pasarela bancaria real y la facturación
electrónica automática.

Trabajamos por sprints. Cada historia va con sus puntos estimados y de qué
depende, por ejemplo `[3 SP] HU-02 Login Android — Depende de: HU-01`. El orden
es siempre: modelos → repositorio simulado → pantallas, y no empezamos una
tarea si la anterior no está terminada. La lista completa de historias está en
el apartado 3.1.

## Documentación y enlaces

- [Apartado 3.1 (Hito 2)](docs/3.1_Documentacion_Analisis_Hito2.md)
- [Sprint 1](docs/sprints/Sprint1.md) y la
  [plantilla del sprint rellenada](docs/sprints/Plantilla_Seguimiento_Sprint1_Cumplimentada.docx)
- Diseño en Figma: https://www.figma.com/design/Kv3FfnZLYRRWRIG5FiGqHo/Sin-t%C3%ADtulo?node-id=0-1&t=XIblCnSIXWcMsSeF-1
- Tablero Trello: https://trello.com/b/x64LGnKM/gym-borosa
- Repositorio del equipo (Hito 1): https://github.com/jose4murciano/GimnasioEquipo5.git
