# 🏘️ Junta de Vecinos Zaror — App de arriendos y transparencia financiera

Aplicación móvil Android (Kotlin + Jetpack Compose) conectada a **3 microservicios Spring Boot** y a una **API externa** (mindicador.cl).
Proyecto de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (DUOC UC) — Evaluación Parcial 4.

## 1. Nombre del proyecto
**Junta de Vecinos Zaror** (`com.example.androidexample`) — gestión de reservas de la sede vecinal, ingresos/gastos y transparencia.

## 2. Integrantes
| Integrante | Rol |
|---|---|
| _[Nombre y apellido]_ | Desarrollo completo: app móvil, microservicios, pruebas unitarias, firma del APK y documentación |

Proyecto desarrollado de forma **individual**. Todos los commits del repositorio y las tareas del tablero de Trello corresponden a un único integrante.

Planificación en Trello: _[pegar enlace del tablero]_

## 3. Funcionalidades
| Perfil | Qué puede hacer |
|---|---|
| **Todos** | Registro (crea cuentas de Vecino) e inicio de sesión contra el microservicio (clave con BCrypt), ver Transparencia (ingresos, gastos, saldo, buscador y filtros), ver indicadores económicos (UF, dólar, euro) |
| **Vecino** | Solicitar reserva de la sede (formulario validado), ver *Mis reservas* por estado, **cancelar** solicitudes pendientes |
| **Secretaría** | Ver todas las reservas, **aprobar / rechazar** (no permite dos aprobadas el mismo día) y notificación local |
| **Tesorería** | Registrar movimientos con foto de la boleta (cámara), **editar** y **eliminar** movimientos |

CRUD completo contra los microservicios: **C**rear (reserva/movimiento) · **R**eer (listas) · **U**pdate (aprobar/rechazar, editar movimiento) · **D**elete (cancelar reserva, eliminar movimiento).

### Usuarios de prueba
El `usuarios-service` crea estas cuentas automáticamente la primera vez que arranca, con IDs fijos 1, 2 y 3 (clave de todas: `Junta1234`):

| Perfil | Correo |
|---|---|
| Vecino | `vecino@junta.cl` |
| Secretaría | `secretaria@junta.cl` |
| Tesorería | `tesoreria@junta.cl` |

También se pueden crear cuentas nuevas desde *Crear cuenta*, que siempre tienen perfil Vecino. Secretaría y Tesorería existen solo como cuentas de prueba.

### Arquitectura
```
App Android (Compose + ViewModel + Retrofit)
   ├── usuarios-service  :8083 .... Spring Boot + JPA + H2  (api/usuarios) — registro y login con BCrypt
   ├── reservas-service  :8081 .... Spring Boot + JPA + H2  (api/reservas)
   ├── finanzas-service  :8082 .... Spring Boot + JPA + H2  (api/movimientos)
   └── mindicador.cl (HTTPS) ...... API externa: UF, dólar, euro
```

## 4. Endpoints utilizados

### Microservicio `usuarios-service` — `http://10.0.2.2:8083`
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/usuarios/registro` | Crea un usuario con perfil Vecino (409 si el correo ya existe) |
| POST | `/api/usuarios/login` | Valida correo y clave; devuelve el usuario (401 si no calzan) |
| GET | `/api/usuarios` · `/api/usuarios/{id}` | Lista / obtiene (nunca incluye la clave) |
| PUT | `/api/usuarios/{id}` | Actualiza el nombre |
| DELETE | `/api/usuarios/{id}` | Elimina (204) |

### Microservicio `reservas-service` — `http://10.0.2.2:8081`
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/reservas` | Lista todas (opcional `?usuarioId=`) |
| GET | `/api/reservas/{id}` | Obtiene una |
| GET | `/api/reservas/ocupada?fecha=dd/MM/yyyy` | `{"ocupada": true/false}` |
| POST | `/api/reservas` | Crea (queda `PENDIENTE`) |
| PUT | `/api/reservas/{id}` | Actualiza datos |
| PATCH | `/api/reservas/{id}/estado?valor=APROBADA` | Cambia estado (409 si la fecha ya está aprobada) |
| DELETE | `/api/reservas/{id}` | Elimina (204) |

### Microservicio `finanzas-service` — `http://10.0.2.2:8082`
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/movimientos` | Lista movimientos |
| GET | `/api/movimientos/resumen` | `{ingresos, gastos, saldo}` |
| GET | `/api/movimientos/{id}` | Obtiene uno |
| POST | `/api/movimientos` | Crea (`tipo`: INGRESO / GASTO) |
| PUT | `/api/movimientos/{id}` | Actualiza |
| DELETE | `/api/movimientos/{id}` | Elimina (204) |

### API externa — `https://mindicador.cl/api`
| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/api` | UF, dólar y euro; se muestran en *Transparencia* y se calcula el saldo aproximado en dólares |

> `10.0.2.2` es el localhost del PC visto desde el emulador. Con celular físico, cambiar `HOST` en
> `app/src/main/java/com/example/androidexample/data/Remote/ApiConfig.kt` por la IP del PC.

## 5. Pasos para ejecutar

**Requisitos:** JDK 17 y Maven 3.9+ (o Docker Desktop), Android Studio (última versión), emulador o celular.

### Opción A: Levantar backend con Docker Compose (Recomendado)
```bash
docker compose up --build -d
```
Para detener los servicios: `docker compose down`

### Opción B: Levantar backend manualmente con Maven
Cada uno en su terminal:
```bash
cd backend/usuarios-service && mvn spring-boot:run     # http://localhost:8083
cd backend/reservas-service && mvn spring-boot:run     # http://localhost:8081
cd backend/finanzas-service && mvn spring-boot:run     # http://localhost:8082
```
Consola de la BD (H2): `http://localhost:8081/h2-console`, `:8082/h2-console` y `:8083/h2-console`  
JDBC URL: `jdbc:h2:file:./data/reservasdb` (o `finanzasdb` / `usuariosdb`) · usuario `sa` · sin clave.

3. **Abrir la app** en Android Studio (carpeta raíz del repo) → *Sync Gradle* → ejecutar en el emulador.
4. Iniciar sesión con las cuentas de prueba de cada perfil (ver *Usuarios de prueba*) y probar.

### Pruebas unitarias
```bash
./gradlew testDebugUnitTest
```
Con cobertura: en Android Studio, clic derecho en `app/src/test` → **Run Tests with Coverage**.  
Herramientas: JUnit 4 + MockK + kotlinx-coroutines-test. Cubren ViewModels (Auth, Reserva, Finanzas, Indicadores), repositorios, validadores, hasher de claves y manejo de errores de red.

### Generar el APK firmado
```bash
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```
La firma está configurada en `app/build.gradle.kts` (`signingConfigs.release`) con el keystore `keystore/junta-release.jks`  
(alias `junta`). Para regenerarlo:
```bash
keytool -genkeypair -v -keystore keystore/junta-release.jks -alias junta -keyalg RSA -keysize 2048 -validity 10000
```
Verificar la firma: `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk`

## 6. Captura del APK firmado y .jks
_[Insertar aquí capturas: (1) carpeta `app/build/outputs/apk/release/` con `app-release.apk`, (2) carpeta `keystore/` con `junta-release.jks`, (3) resultado de `apksigner verify`]_

El APK firmado también queda en la carpeta `apk/` del repositorio.

## Estructura del repositorio
```
├── app/                      # App Android (Kotlin + Compose)
├── backend/
│   ├── usuarios-service/     # Spring Boot :8083 (con Dockerfile)
│   ├── reservas-service/     # Spring Boot :8081 (con Dockerfile)
│   └── finanzas-service/     # Spring Boot :8082 (con Dockerfile)
├── docker-compose.yml        # Orquestación de contenedores para el backend
├── keystore/junta-release.jks
├── apk/                      # APK firmado
└── README.md
```
