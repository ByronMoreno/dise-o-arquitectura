# Proyecto Spring Boot - Principios SOLID

Este proyecto es una aplicación desarrollada con **Spring Boot 3.x**, **Java 21**, **Gradle** y persistencia en **PostgreSQL**, diseñada para demostrar de manera clara y didáctica la aplicación de los principios de diseño de software **S.O.L.I.D.**.

---

## 🛠️ Tecnologías y Librerías

- **Java**: 21 (LTS)
- **Framework**: Spring Boot 3.2.5
- **Gestor de dependencias y construcción**: Gradle 8.7 (con Gradle Wrapper)
- **Persistencia**: Spring Data JPA / Hibernate
- **Base de Datos**: PostgreSQL (base de datos: `solid`)
- **Boilerplate reduction**: Project Lombok (con inyección por constructor mediante campos `final`)
- **Validación**: Jakarta Bean Validation (`spring-boot-starter-validation`)

---

## 📐 Demostración de los Principios SOLID

| Principio | Significado | Implementación en este proyecto |
|---|---|---|
| **S** | **Single Responsibility Principle (SRP)** | - Cada clase tiene una única razón para cambiar.<br>- `ClienteController`: únicamente maneja peticiones HTTP y códigos de estado.<br>- `ClienteServiceImpl`: orquesta únicamente reglas de negocio.<br>- `ClienteRepository`: encapsula exclusivamente el acceso a datos.<br>- `ClienteMapper`: convierte entre entidades y DTOs.<br>- `GlobalExceptionHandler`: centraliza el formateo de errores. |
| **O** | **Open/Closed Principle (OCP)** | - La lógica de negocio está abierta a extensión pero cerrada a modificación.<br>- Se definen interfaces como `ClienteService` y `PedidoService`. Se pueden añadir implementaciones alternativas (p. ej. `ClienteServiceCacheImpl`, `ClienteServiceV2Impl`) sin modificar los controladores que las consumen. |
| **L** | **Liskov Substitution Principle (LSP)** | - Las implementaciones concretas (`ClienteServiceImpl`, `PedidoServiceImpl`) cumplen estrictamente los contratos de sus interfaces sin alterar el comportamiento esperado ni lanzar excepciones inesperadas que rompan el contrato. |
| **I** | **Interface Segregation Principle (ISP)** | - Las interfaces son pequeñas, específicas y cohesivas.<br>- `ClienteService` solo expone operaciones de clientes.<br>- `PedidoService` solo expone operaciones de pedidos.<br>- Los repositorios de Spring Data JPA segregan las operaciones necesarias en capas finas. |
| **D** | **Dependency Inversion Principle (DIP)** | - Los módulos de alto nivel (Controladores) **no** dependen de módulos de bajo nivel (Implementaciones concretas `*ServiceImpl`). Ambos dependen de **abstracciones** (interfaces `*Service`).<br>- La inyección de dependencias se realiza mediante campos marcados como `private final` junto con la anotación `@RequiredArgsConstructor` de Lombok. |

---

## 🏗️ Estructura del Proyecto

```text
ejemplo spring boot SOLID/
├── build.gradle                          # Dependencias y configuración de Java 21
├── settings.gradle                       # Nombre del proyecto
├── gradlew / gradlew.bat                 # Wrapper de Gradle
├── src/
│   ├── main/
│   │   ├── java/com/solid/ejemplo/
│   │   │   ├── SolidApplication.java     # Clase principal de arranque
│   │   │   ├── controller/               # Capa REST (SRP y DIP)
│   │   │   │   ├── ClienteController.java
│   │   │   │   └── PedidoController.java
│   │   │   ├── dto/                      # Objetos de transferencia (SRP)
│   │   │   │   ├── request/
│   │   │   │   │   ├── ClienteRequestDto.java
│   │   │   │   │   └── PedidoRequestDto.java
│   │   │   │   └── response/
│   │   │   │       ├── ClienteResponseDto.java
│   │   │   │       └── PedidoResponseDto.java
│   │   │   ├── exception/                # Manejo centralizado de errores
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── mapper/                   # Mapeadores Entity <-> DTO (SRP)
│   │   │   │   ├── ClienteMapper.java
│   │   │   │   └── PedidoMapper.java
│   │   │   ├── model/                    # Entidades JPA (SRP)
│   │   │   │   ├── Cliente.java
│   │   │   │   └── Pedido.java
│   │   │   ├── repository/               # Repositorios JPA (ISP y DIP)
│   │   │   │   ├── ClienteRepository.java
│   │   │   │   └── PedidoRepository.java
│   │   │   └── service/                  # Capa de Negocio (OCP, ISP, DIP)
│   │   │       ├── ClienteService.java
│   │   │       ├── PedidoService.java
│   │   │       └── impl/
│   │   │           ├── ClienteServiceImpl.java
│   │   │           └── PedidoServiceImpl.java
│   │   └── resources/
│   │       └── application.properties    # Conexión a PostgreSQL (base 'solid')
│   └── test/
│       └── java/com/solid/ejemplo/
│           └── SolidApplicationTests.java
```

---

## 🗄️ Modelo de Datos y Entidades

### 1. Cliente (1)
- `id` (Long, PK)
- `nombre` (String, max 100)
- `email` (String, único, max 120)
- `telefono` (String, max 20)
- `direccion` (String, max 200)
- Relación: `@OneToMany` hacia `Pedido`

### 2. Pedido (N)
- `id` (Long, PK)
- `numeroPedido` (String, único, max 50)
- `fecha` (LocalDate)
- `total` (BigDecimal, precisión 10, escala 2)
- `estado` (String, max 30)
- Relación: `@ManyToOne` hacia `Cliente` (FK: `cliente_id`)

---

## ⚙️ Configuración de Base de Datos (`application.properties`)

Antes de iniciar la aplicación, asegúrate de tener creada la base de datos `solid` en tu servidor PostgreSQL:

```sql
CREATE DATABASE solid;
```

Parámetros en `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/solid
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

## 🚀 Cómo Ejecutar el Proyecto

1. Abrir una terminal en la carpeta del proyecto:
   ```bash
   cd "ejemplo spring boot SOLID"
   ```

2. Compilar y verificar el código:
   ```bash
   .\gradlew.bat compileJava
   ```

3. Ejecutar la aplicación:
   ```bash
   .\gradlew.bat bootRun
   ```

La aplicación quedará disponible en `http://localhost:8080`.

---

## 📡 Catálogo de Endpoints REST

### Clientes (`/api/clientes`)
- `GET /api/clientes` - Listar todos los clientes.
- `GET /api/clientes/{id}` - Obtener cliente por ID.
- `POST /api/clientes` - Crear un nuevo cliente.
- `PUT /api/clientes/{id}` - Actualizar un cliente existente.
- `DELETE /api/clientes/{id}` - Eliminar un cliente.

#### Ejemplo de Solicitud POST / PUT (`ClienteRequestDto`):
```json
{
  "nombre": "Carlos Mendoza",
  "email": "carlos.mendoza@email.com",
  "telefono": "+593987654321",
  "direccion": "Av. Amazonas y Colón, Quito"
}
```

### Pedidos (`/api/pedidos`)
- `GET /api/pedidos` - Listar todos los pedidos.
- `GET /api/pedidos/{id}` - Obtener pedido por ID.
- `GET /api/pedidos/cliente/{clienteId}` - Listar pedidos de un cliente.
- `POST /api/pedidos` - Registrar un nuevo pedido.
- `PUT /api/pedidos/{id}` - Actualizar un pedido existente.
- `DELETE /api/pedidos/{id}` - Eliminar un pedido.

#### Ejemplo de Solicitud POST / PUT (`PedidoRequestDto`):
```json
{
  "numeroPedido": "PED-2026-0001",
  "fecha": "2026-11-29",
  "total": 149.99,
  "estado": "PENDIENTE",
  "clienteId": 1
}
```
