# Trato Hecho App

Aplicación Android (Kotlin + Jetpack Compose, MVVM) para que los empleados armen cotizaciones a sus clientes.
Se conecta a un **microservicio propio en Spring Boot** que guarda los datos en MySQL y consume la **API externa mindicador.cl** para convertir el total a UF y dólares.

## Contenido

| Carpeta | Qué es |
|---|---|
| `App_Mobiles_Caso_Trato_Hecho_EV3-main/` | App Android (Android Studio) |
| `api-cotizaciones-springboot/` | Microservicio Spring Boot 3.4 (Java 17, Maven) + `Script.sql` |
| `Keys de la apk/` | Keystore de firma (`Keys`, PKCS#12) y APK debug |
| `Ngrok/` | `ngrok.exe` para publicar el microservicio |
| `app-release.apk` | APK release firmado |

## Integraciones

### API externa: mindicador.cl

| Método | URL | Uso en la app |
|---|---|---|
| GET | `https://mindicador.cl/api` | Valor de la UF y del dólar en pesos |

- Código: `data/Remote/IndicadoresApi.kt` (Retrofit) y `data/model/ConversorMoneda.kt`.
- `CotizacionViewModel.cargarIndicadores()` la consulta al abrir la app; si falla, la pantalla de cotización muestra el error y un botón **Reintentar**.
- Al elegir UF o USD, la pantalla muestra el total en CLP y su equivalente en la moneda elegida.

### Microservicio propio: Spring Boot (`api-cotizaciones-springboot`, puerto 3000)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/login` | Inicia sesión; registra al empleado si no existe y guarda el acceso en `historial_logins` | 200, 401 si falta correo o clave |
| POST | `/api/cotizaciones` | Guarda los productos de una cotización | 200, 400 si `items` viene vacío |
| GET | `/api/cotizaciones` | Lista todos los productos cotizados | 200 |

Capas: `controller` → `service` → `repository` (Spring Data JPA) → `model` (entidades `Usuario`, `HistorialLogin`, `CotizacionItem`). Los errores se responden como `{ "success": false, "mensaje": "..." }` desde `ErrorHandler`.

## Cómo ejecutar

Requisitos: XAMPP (MySQL), JDK 17 o superior, Maven (o IntelliJ IDEA, que lo trae incluido), Android Studio, ngrok.

1. **Base de datos:** iniciar MySQL en XAMPP y ejecutar `api-cotizaciones-springboot/Script.sql` en phpMyAdmin.
2. **Microservicio:**
   ```bash
   cd api-cotizaciones-springboot
   mvn spring-boot:run
   ```
   Queda en `http://localhost:3000`. Probar: `http://localhost:3000/api/cotizaciones` debe mostrar los 3 productos de ejemplo.
   (Alternativa: abrir la carpeta en IntelliJ IDEA y ejecutar `ApiCotizacionesApplication`.)
3. **Túnel:** `ngrok http 3000`. Si la URL no es `https://unelected-backtalk-unhitched.ngrok-free.dev/`, cambiar `BASE_URL` en `RetrofitInstance.kt`.
4. **App:** abrir `App_Mobiles_Caso_Trato_Hecho_EV3-main/` en Android Studio y ejecutar. Usuario de prueba: `empleado1@empresa.cl` / `123456`.

## Pruebas

- **App:** `./gradlew testDebugUnitTest`
  - `PruebasUnitarias.kt`: 10 pruebas de modelos y cálculo de subtotal, IVA y total.
  - `IndicadoresTest.kt`: 6 pruebas de la API externa (lectura del JSON de mindicador.cl y conversión a UF/USD).
- **Microservicio:** `mvn test` (no necesita MySQL: usa H2 en memoria)
  - `ApiCotizacionesTest.java`: 6 pruebas MockMvc de login y cotizaciones.

## APK firmado

Android Studio → Build → Generate Signed App Bundle / APK → APK → keystore `Keys de la apk/Keys` → variante `release`. El APK queda en `app/release/app-release.apk`.
