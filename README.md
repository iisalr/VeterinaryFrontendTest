# VeterinaryFrontendTest
# 🐾 Veterinary Frontend

Interfaz web de un sistema de gestión para una veterinaria: catálogo de productos, carrito de compras, pedidos y agendamiento de citas, con un panel de administración para el personal.

Este repositorio es el **frontend** del proyecto. Consume la API REST del repositorio [VeterinaryBackendTest](https://github.com/iisalr/VeterinaryBackendTest).

## ✨ Funcionalidades

**Clientes**
- Registro, inicio de sesión y recuperación de contraseña por correo.
- Catálogo de productos con búsqueda (visible sin iniciar sesión).
- Carrito de compras y creación de pedidos.
- Historial de pedidos y detalle de cada pedido.
- Agendamiento de citas y consulta de su historial.
- Perfil de usuario y formulario de contacto.

**Administradores**
- Menú de administración.
- Gestión de usuarios, productos, sucursales (establecimientos), pedidos y citas.

## 🧰 Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.1.4 |
| Vistas | JSF (Jakarta Faces 3.0) + PrimeFaces 12 (XHTML) |
| Inyección de dependencias | CDI (Weld) |
| Seguridad | Spring Security, JWT (jjwt / java-jwt), filtro de sesión |
| Correo | Spring Boot Starter Mail (SMTP) |
| Estilos | CSS por página |
| Build | Maven (empaquetado WAR) |

## 🏗️ Estructura

```
src/main
├── java
│   ├── Application.java
│   ├── configuration/   # Configuración de seguridad
│   ├── controller/      # Beans de JSF (login, catálogo, carrito, citas, admin...)
│   ├── filter/          # SessionFilter: protege las páginas que requieren sesión
│   └── service/         # Clientes HTTP hacia el backend, correo y cifrado
├── resources/           # application.properties
└── webapp
    ├── *.xhtml          # Páginas (login, catalog, order, appointment, ...)
    ├── WEB-INF/         # web.xml, faces-config.xml, beans.xml
    └── resources/demo/  # Estilos e imágenes
```

## 🔐 Cómo funciona la autenticación

1. El usuario inicia sesión y el frontend se la solicita al backend, que devuelve un **token JWT**.
2. El frontend guarda al usuario en sesión y envía el token en el header `Authorization: Bearer <token>` en cada llamada a la API.
3. `SessionFilter` redirige a `login.xhtml` si se intenta entrar a una página protegida sin sesión. Son públicas: `login`, `catalog`, `register` y las pantallas de recuperación de contraseña.

## ✅ Requisitos

- JDK 17
- Maven 3.8+
- Un servidor Tomcat 10.1+ (Jakarta EE 9+)
- El **backend** corriendo (ver [VeterinaryBackendTest](https://github.com/iisalr/VeterinaryBackendTest))
- La librería compartida de modelos **`VeterinaryModelTest` 1.0** instalada en tu repositorio Maven local (`~/.m2`). Ambos proyectos dependen de ella y no está incluida en este repositorio.

## ⚙️ Configuración

Edita `src/main/resources/application.properties`:

```properties
# Cuenta SMTP para el envío de correos (recuperación de contraseña)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=<tu_correo>
spring.mail.password=<contraseña_de_aplicación>

# Remitente y expiración del token de recuperación (ms)
app.email.from=<remitente>
app.reset.token.expiry=86400000

# Clave e IV de cifrado
app.encryption.key=<tu_clave>
app.encryption.iv=<tu_iv>
```


La URL del backend está definida en los servicios (`src/main/java/service`) como:

```
http://localhost:8080/VeterinaryBackendTest/api
```

Si despliegas el backend en otra dirección, cámbiala allí.

## 🚀 Ejecución

```bash
# 1. Clonar
git clone https://github.com/iisalr/VeterinaryFrontendTest.git
cd VeterinaryFrontendTest

# 2. Compilar y generar el WAR
mvn clean package

# 3. Desplegar target/VeterinaryFrontendTest-1.0-SNAPSHOT.war en Tomcat
```

Con el backend ya levantado, abre:

```
http://localhost:8080/VeterinaryFrontendTest/
```

(redirige a `login.xhtml`).

## 🔗 Proyecto completo

| Repositorio | Rol |
|---|---|
| [VeterinaryFrontendTest](https://github.com/iisalr/VeterinaryFrontendTest) | Interfaz web (este repo) |
| [VeterinaryBackendTest](https://github.com/iisalr/VeterinaryBackendTest) | API REST + base de datos MySQL |

## 👥 Autoría

Proyecto desarrollado en equipo. Consulta la pestaña *Contributors* del repositorio.
