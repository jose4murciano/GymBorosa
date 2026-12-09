# Borosa Fitness Club - Plataforma Integral de Gestión de Gimnasio

Proyecto Integrador desarrollado para el ciclo formativo de **2º de Desarrollo de Aplicaciones Multiplataforma (DAM)** del *IES Virgen del Carmen* (Jaén).

## 1. Descripción del Proyecto

Sistema informático completo y centralizado para la gestión integral de un centro deportivo con múltiples disciplinas (CrossFit, Yoga, Pilates, Spinning, etc.). El ecosistema se compone de diferentes aplicaciones sincronizadas a través de una API REST central:

* [**App Android (Jetpack Compose):**](./android/) Destinada a los clientes para la consulta de horarios, reservas de clases, gestión de bonos, pagos en efectivo/Bizum, área social con mensajería, control de códigos QR de acceso y compra de equipamiento.
* [**Web de Administración (React):**](./webAdmin/) Panel exclusivo para el personal autorizado para gestionar usuarios, bloquear/desbloquear cuentas, programar horarios semanales, validar pagos y controlar la asistencia.
* [**Web de Clases (React):**](./webClases/) Interfaz en tiempo real optimizada para pantallas/televisiones en las salas de entrenamiento, mostrando los asistentes acreditados por QR y la información de la próxima sesión.
* [**API REST (Spring Boot):**](./api/) Núcleo backend con persistencia relacional, seguridad basada en tokens JWT y comunicación externa para la gestión de stock de equipamiento.

---

## 2. Arquitectura del Sistema

La plataforma sigue una arquitectura cliente-servidor centralizada. Las aplicaciones cliente se comunican con una API REST desarrollada con Spring Boot, que gestiona la lógica de negocio, la seguridad y el acceso a la base de datos.

```mermaid
flowchart TB
    subgraph CLIENTES["Aplicaciones cliente"]
        direction LR
        ANDROID["App Android<br/>Kotlin · Jetpack Compose"]
        ADMIN["Web de Administración<br/>React"]
        CLASES["Web de Clases<br/>React"]
    end

    API["API REST<br/>Spring Boot · JWT · JPA"]
    BD[("Base de datos relacional")]
    STOCK["Servicio externo<br/>de gestión de stock"]

    ANDROID -->|REST / HTTPS| API
    ADMIN -->|REST / HTTPS| API
    CLASES -->|Consulta de datos| API

    API --> BD
    API <--> |Integración externa| STOCK
```

---

## 3. Tecnologías Utilizadas

* **Desarrollo Móvil:** Kotlin, Jetpack Compose, Navigation Compose, MVVM, ViewModel, StateFlow, Cámara/Lector QR.
* **Desarrollo Web:** React, componentes reutilizables, React Router, gestión de rutas protegidas y autenticación.
* **Backend y Base de Datos:** Spring Boot, REST API, JPA/Hibernate, base de datos relacional, seguridad JWT y roles.
* **Servicios Externos y DevOps:** Firebase, Docker, control de versiones con Git y despliegue en entornos locales/remotos (Raspberry Pi / AWS).

---

## 4. Organización del Trabajo y Gestión de Dependencias

El desarrollo se organiza siguiendo una metodología ágil basada en Sprints. Cada tarea del tablero de trabajo cumple con dos reglas estrictas:

1. **Estimación en Puntos de Historia (SP) o Horas:** Cada tarjeta incluye su peso estimado (ejemplo: `[5 SP] HU-01 - Login en Android`).
2. **Declaración Explícita de Dependencias:** Ningún desarrollador inicia una tarea si su predecesora no está finalizada (`Depende de: [ID_HU]`).

### Orden Lógico de Ejecución
1. **Modelos de datos y DTOs:** Base estructural compartida.
2. **Interfaz del Repositorio y FakeRepository (Mocks):** Datos simulados para permitir el desarrollo paralelo del frontend sin bloqueos.
3. **Vistas e Interfaces Gráficas:** Pantallas en Android Compose y React que consumen los servicios simulados antes de conectar con la API real.

```text
[HU-00: Modelos DTO (2 SP)]
       |
       v (Bloquea a HU-01)
[HU-01: FakeGymRepository (3 SP)]
       |
       v (Bloquea a HU-02)
[HU-02: Pantalla Catálogo Compose (5 SP)]
       |
       v (Bloquea a HU-03)
[HU-03: Botón Reserva & Descuento Bono (5 SP)]
```

---

## 5. Documentación de Análisis (`/docs`)

Toda la documentación técnica y de análisis previo se centraliza en el directorio [`./docs/`](./docs/) siguiendo esta estructura:

| Elemento de Análisis | Contenido Incluido | Propósito Técnico |
| :--- | :--- | :--- |
| **Diagrama de Casos de Uso (UML)** | Actores (*Cliente*, *Administrador*, *Sistema Lector QR*), límites del sistema y relaciones `<<include>>` / `<<extend>>`. | Delimita el alcance de cada aplicación y define los permisos y flujos obligatorios o condicionales. |
| **Diagrama Entidad-Relación (E/R)** | Entidades principales (*Usuario*, *Bono*, *Clase*, *Reserva*, *Equipamiento*), claves primarias/foráneas y cardinalidades. | Estructura el esquema relacional y las tablas que genera JPA/Hibernate en la base de datos. |
| **Prototipos de Interfaz (Wireframes)** | Bocetos y diseños de pantallas para la App Android y las aplicaciones web en React. | Guía la maquetación del Frontend utilizando datos simulados (*Mocks*). |
| **Product Backlog Estimado** | Tabla maestra de Historias de Usuario (HUs) de todos los módulos con rol, prioridad, estimación y dependencias. | Secuencia el orden de desarrollo para evitar bloqueos técnicos entre equipos. |

### Actores y Dependencias Funcionales Principales
* **Cliente:** Consulta horarios, gestiona bonos, realiza pagos (Bizum/efectivo), compra equipamiento y accede mediante QR.
* **Administrador:** Gestiona usuarios (altas, bloqueos/desbloqueos), programa horarios semanales, valida pagos y supervisa asistencia.
* **Sistema Lector QR / Web de Clases:** Valida códigos de acceso y actualiza en tiempo real los asistentes en pantalla.
* **Relaciones clave:** *Reservar Clase* incluye obligatoriamente (`<<include>>`) *Validar Autenticación JWT*; *Validar Acceso QR* puede extenderse (`<<extend>>`) a *Notificar Aforo Completo en Pantalla*.

---

## 6. Ejecución, Calidad y Pruebas (Memoria Técnica)

El seguimiento detallado de cada iteración se documenta semanalmente utilizando la plantilla oficial de Sprints. A continuación se detallan los criterios transversales aplicados al proyecto:

### 6.1. Elaboración de la documentación técnica
Mantenimiento continuo de la arquitectura cliente-servidor, diagramas UML, modelo E/R, wireframes y guías de despliegue en el repositorio.

### 6.2. Grado de cumplimiento de las previsiones de orden y tiempo
Comparativa semanal entre las horas/puntos estimados y el tiempo real invertido por cada miembro en los tableros de Sprint.

### 6.3. Aplicación de criterios de calidad establecidos
* **Backend:** Arquitectura en capas (Controller, Service, Repository), manejo global de excepciones y código limpio.
* **Android:** Patrón arquitectónico MVVM, gestión reactiva del estado mediante `StateFlow` y desacoplamiento con repositorios.
* **Web (React):** Componentización modular, reutilización de hooks y separación de lógica de negocio respecto a la vista.

### 6.4. Normas de seguridad aplicadas
* **Autenticación y Autorización:** Uso de tokens **JWT** sin estado en la API REST y control de acceso basado en roles (`ROLE_USER`, `ROLE_ADMIN`).
* **Protección de Rutas y Cuentas:** Rutas protegidas en React según rol, validación de estado de cuenta (bloqueo de acceso a usuarios inactivos/bloqueados) y cifrado de credenciales.

### 6.5. Localización y descripción de problemas
Registro estructurado de incidencias técnicas detectadas durante el desarrollo (sincronización de estado en tiempo real en la Web de Clases, validación de lectura QR o integración con el servicio externo de stock).

### 6.6. Propuesta razonada de soluciones alternativas
Documentación de las decisiones técnicas tomadas ante bloqueos (uso de `FakeRepository` para desacoplar el desarrollo UI del backend, polling o WebSockets para la actualización de pantallas de sala, etc.).

## 6.7. Batería de pruebas del sistema
* **Pruebas de API REST:** Colecciones de validación de endpoints, códigos de estado HTTP y expiración/validez de tokens JWT.
* **Pruebas de Integración:** Verificación de flujos críticos de negocio: registro -> compra/asignación de bono -> validación de pago por Admin -> reserva de clase -> lectura de QR -> actualización en Web de Clases.
* **Pruebas de Interfaz:** Validación de usabilidad, navegación y adaptabilidad en dispositivos móviles y pantallas de sala.

---

## 7. Plantilla de Seguimiento por Sprint

Cada entrega semanal incorpora un registro con la siguiente estructura estándar:

1. **Datos Generales del Sprint:** Número de Sprint, fechas, módulos trabajados y reparto de roles.
2. **Planificación (Sprint Backlog):** Objetivo del MVP del sprint y tabla de tareas:
   * `ID HU` | `Descripción` | `Responsable` | `Estimación (SP/H)` | `Depende de` | `Estado`
3. **Diario de Trabajo y Seguimiento:** Avances diarios y cumplimiento de tiempos.
4. **Pruebas de Calidad y Seguridad:** Resultados de validación de las HUs completadas.
5. **Registro de Dificultades y Soluciones:** Tabla de incidencias técnicas y solución aplicada.
6. **Entregables y Estado del Repositorio:** Enlaces a commits/ramas de entrega y evidencias visuales (capturas de pantalla).

---

## 8. Autores

* José María Murciano Jurado — 2º DAM, IES Virgen del Carmen (Jaén)
* Juan Román Castillo González — 2º DAM, IES Virgen del Carmen (Jaén)
* Juan Quero Pérez — 2º DAM, IES Virgen del Carmen (Jaén)
