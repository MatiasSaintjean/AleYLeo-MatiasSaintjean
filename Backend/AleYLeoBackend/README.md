# Ale y Leo API

API REST de Ale y Leo para Android. Spring Boot 3.5.14, Java 17 como nivel de lenguaje, Spring Security, JWT, JPA y H2 persistente. Para ejecutar las instrucciones usa JDK 21.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Base de laboratorio: `http://127.0.0.1:8080/api`. El catálogo es público. La base H2 se guarda en `data/`, relativa al directorio desde el que se inicia el backend. Para un dispositivo conectado, usa `adb reverse tcp:8080 tcp:8080` según el README de Android.

| Método | Ruta relativa a /api | Acceso |
|---|---|---|
| GET | /productos, /productos/{id}, /categorias | Público |
| POST | /auth/registro, /auth/login | Público |
| GET | /pedidos, /pedidos/{id} | Cliente (propios) o administración |
| POST | /pedidos | Cuenta autenticada |
| POST | /admin/productos, /admin/categorias | Administración |
| PUT, DELETE | /admin/productos/{id}, /admin/categorias/{id} | Administración |
| PATCH | /admin/pedidos/{id}/estado | Administración |

Para iniciar sesión envía `{"email":"cliente@aleyleo.test","clave":"Cliente123!"}` a `POST /auth/login`. Administración usa `admin@aleyleo.test` y `Admin123!`. Son cuentas ficticias de laboratorio.

Envía el token en `Authorization: Bearer TOKEN`. Dura una hora y se invalida al reiniciar el servidor. Para crear un pedido envía `direccion`, `pagoSimulado: true` e `items` con `productoId` y `cantidad`. Android envía `Idempotency-Key` con un UUID por intento. Repetir la misma compra con esa clave devuelve el pedido original sin descontar stock otra vez. Los estados son `RECIBIDO`, `EN_PREPARACION` y `FINALIZADO`.
