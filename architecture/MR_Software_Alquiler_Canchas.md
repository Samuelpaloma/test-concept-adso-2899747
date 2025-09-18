# MR - Software de Alquiler de Canchas

## 1. Entendimiento Arquitectónico

### 1.1 Arquitectura por Capas

```
┌─────────────────────────────────────┐
│           CAPA DE PRESENTACIÓN      │
│         (Controllers + DTOs)        │
└─────────────────────────────────────┘
                    │
┌─────────────────────────────────────┐
│           CAPA DE SERVICIOS         │
│              (Services)             │
└─────────────────────────────────────┘
                    │
┌─────────────────────────────────────┐
│         CAPA DE ACCESO A DATOS      │
│           (Repositories)            │
└─────────────────────────────────────┘
                    │
┌─────────────────────────────────────┐
│           CAPA DE DATOS             │
│         (Models + Base de Datos)    │
└─────────────────────────────────────┘
```

### 1.2 Componentes por Capa

#### **Capa de Presentación**
- **Controllers**: Manejan las peticiones HTTP
- **DTOs**: Data Transfer Objects para transferencia de datos
- **Validaciones**: Validación de entrada de datos

#### **Capa de Servicios**
- **Services**: Lógica de negocio
- **Mappers**: Conversión entre DTOs y Models
- **Validaciones de negocio**

#### **Capa de Acceso a Datos**
- **Repositories**: Interfaces para acceso a datos
- **JPA/Hibernate**: ORM para mapeo objeto-relacional

#### **Capa de Datos**
- **Models**: Entidades JPA (mapeo objeto-relacional)
- **Base de Datos**: MySQL/PostgreSQL
- **Tablas**: Entidades del modelo relacional

### 1.3 Flujo de Datos
```
Request → Controller → Service → Repository → Model → Database
Response ← Controller ← Service ← Repository ← Model ← Database
```

### 1.4 Componentes del Sistema

#### **Controllers**
- Manejan las peticiones HTTP
- Reciben DTOs como entrada
- Retornan DTOs como respuesta
- Validan datos de entrada

#### **Services**
- Contienen la lógica de negocio
- Reciben DTOs del Controller
- Convierten DTOs a Models para persistencia
- Convierten Models a DTOs para respuesta

#### **Repositories**
- Interfaces para acceso a datos
- Extienden JpaRepository
- Métodos personalizados de consulta
- Trabajan con Models (entidades JPA)

#### **Models (Entidades JPA)**
- Representan las tablas de la base de datos
- Anotaciones JPA (@Entity, @Table, @Id, etc.)
- Relaciones entre entidades
- Mapeo objeto-relacional

#### **DTOs**
- Data Transfer Objects
- Transferencia de datos entre capas
- Validaciones de entrada
- Estructura de respuesta

### 1.5 Patrones a Implementar
- **Repository Pattern**: Para acceso a datos
- **DTO Pattern**: Para transferencia de datos
- **Service Layer**: Para lógica de negocio
- **Model/Entity**: Para mapeo de base de datos

## 2. Modelado de Datos

### 2.1 Entidades del Sistema

#### **USUARIO (Cliente)**
```sql
CREATE TABLE usuario (
    id_usuario BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado ENUM('activo', 'inactivo') DEFAULT 'activo'
);
```

#### **TIPO_CANCHA**
```sql
CREATE TABLE tipo_cancha (
    id_tipo BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion TEXT,
    capacidad_maxima INT
);
```

#### **CANCHA**
```sql
CREATE TABLE cancha (
    id_cancha BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    id_tipo_cancha BIGINT NOT NULL,
    descripcion TEXT,
    estado ENUM('disponible', 'mantenimiento', 'fuera_servicio') DEFAULT 'disponible',
    ubicacion VARCHAR(200),
    FOREIGN KEY (id_tipo_cancha) REFERENCES tipo_cancha(id_tipo)
);
```

#### **HORARIO**
```sql
CREATE TABLE horario (
    id_horario BIGINT PRIMARY KEY AUTO_INCREMENT,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    dia_semana ENUM('lunes', 'martes', 'miercoles', 'jueves', 'viernes', 'sabado', 'domingo') NOT NULL,
    disponible BOOLEAN DEFAULT TRUE
);
```

#### **ESTADO_RESERVA**
```sql
CREATE TABLE estado_reserva (
    id_estado BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion TEXT
);
```

#### **TARIFA**
```sql
CREATE TABLE tarifa (
    id_tarifa BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_tipo_cancha BIGINT NOT NULL,
    id_horario BIGINT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(5,2) DEFAULT 0,
    fecha_vigencia DATE,
    FOREIGN KEY (id_tipo_cancha) REFERENCES tipo_cancha(id_tipo),
    FOREIGN KEY (id_horario) REFERENCES horario(id_horario)
);
```

#### **RESERVA**
```sql
CREATE TABLE reserva (
    id_reserva BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_usuario BIGINT NOT NULL,
    id_cancha BIGINT NOT NULL,
    id_horario BIGINT NOT NULL,
    id_estado_reserva BIGINT NOT NULL,
    id_tarifa BIGINT NOT NULL,
    fecha_reserva DATE NOT NULL,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_cancha) REFERENCES cancha(id_cancha),
    FOREIGN KEY (id_horario) REFERENCES horario(id_horario),
    FOREIGN KEY (id_estado_reserva) REFERENCES estado_reserva(id_estado),
    FOREIGN KEY (id_tarifa) REFERENCES tarifa(id_tarifa)
);
```

#### **PAGO**
```sql
CREATE TABLE pago (
    id_pago BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_reserva BIGINT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    metodo_pago ENUM('efectivo', 'tarjeta', 'transferencia') NOT NULL,
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado_pago ENUM('pendiente', 'completado', 'rechazado') DEFAULT 'pendiente',
    FOREIGN KEY (id_reserva) REFERENCES reserva(id_reserva)
);
```

#### **FACTURA**
```sql
CREATE TABLE factura (
    id_factura BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_pago BIGINT NOT NULL,
    numero_factura VARCHAR(50) UNIQUE NOT NULL,
    fecha_emision TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    email_enviado BOOLEAN DEFAULT FALSE,
    archivo_pdf VARCHAR(255),
    FOREIGN KEY (id_pago) REFERENCES pago(id_pago)
);
```

#### **ADMINISTRADOR**
```sql
CREATE TABLE administrador (
    id_admin BIGINT PRIMARY KEY AUTO_INCREMENT,
    usuario VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    rol ENUM('admin', 'super_admin') DEFAULT 'admin',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2.2 Relaciones Principales

- **Usuario** → **Reserva** (1:N)
- **Cancha** → **Reserva** (1:N)
- **Tipo_Cancha** → **Cancha** (1:N)
- **Reserva** → **Pago** (1:1)
- **Pago** → **Factura** (1:1)
- **Horario** → **Reserva** (1:N)
- **Tarifa** → **Reserva** (1:N)
- **Estado_Reserva** → **Reserva** (1:N)

### 2.3 Índices Recomendados

```sql
-- Índices para optimizar consultas frecuentes
CREATE INDEX idx_reserva_fecha ON reserva(fecha_reserva);
CREATE INDEX idx_reserva_usuario ON reserva(id_usuario);
CREATE INDEX idx_reserva_cancha ON reserva(id_cancha);
CREATE INDEX idx_reserva_estado ON reserva(id_estado_reserva);
CREATE INDEX idx_pago_reserva ON pago(id_reserva);
CREATE INDEX idx_factura_pago ON factura(id_pago);
```

### 2.4 Datos de Inicialización

```sql
-- Estados de reserva
INSERT INTO estado_reserva (nombre, descripcion) VALUES
('pendiente', 'Reserva creada pero no confirmada'),
('confirmada', 'Reserva confirmada y lista'),
('cancelada', 'Reserva cancelada por el usuario'),
('completada', 'Reserva completada exitosamente');

-- Tipos de cancha
INSERT INTO tipo_cancha (nombre, descripcion, capacidad_maxima) VALUES
('Fútbol', 'Cancha de fútbol 11', 22),
('Fútbol 7', 'Cancha de fútbol 7', 14),
('Tenis', 'Cancha de tenis individual', 2),
('Básquet', 'Cancha de básquet', 10),
('Voleibol', 'Cancha de voleibol', 12);

-- Horarios base
INSERT INTO horario (hora_inicio, hora_fin, dia_semana) VALUES
('06:00:00', '08:00:00', 'lunes'),
('08:00:00', '10:00:00', 'lunes'),
('10:00:00', '12:00:00', 'lunes'),
('12:00:00', '14:00:00', 'lunes'),
('14:00:00', '16:00:00', 'lunes'),
('16:00:00', '18:00:00', 'lunes'),
('18:00:00', '20:00:00', 'lunes'),
('20:00:00', '22:00:00', 'lunes');
-- Repetir para todos los días de la semana
```

## 3. Consideraciones Técnicas

### 3.1 Tecnologías
- **Backend**: Spring Boot 3.x
- **Base de Datos**: MySQL 8.0 o PostgreSQL 15
- **ORM**: JPA/Hibernate
- **Seguridad**: Spring Security
- **Validación**: Bean Validation

### 3.2 Validaciones de Negocio
- Un usuario no puede reservar la misma cancha en el mismo horario
- Las reservas solo se pueden hacer con 24 horas de anticipación
- Los pagos deben ser procesados antes de confirmar la reserva
- Las facturas se generan automáticamente al completar el pago
