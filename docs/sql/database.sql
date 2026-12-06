-- Proveeduría escolar: base de datos y tablas
CREATE DATABASE IF NOT EXISTS proveeduria CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE proveeduria;

-- Una sola tabla para toda la jerarquía de productos.
-- "tipo" indica la clase; las columnas que no aplican a ese tipo quedan en NULL.
CREATE TABLE IF NOT EXISTS producto (
                                        codigo         VARCHAR(20)    NOT NULL,
    tipo           VARCHAR(30)    NOT NULL,
    nombre         VARCHAR(100)   NOT NULL,
    precio         DECIMAL(10,2)  NOT NULL,
    stock          INT            NOT NULL,
    idioma         VARCHAR(30)    NULL,
    talla          VARCHAR(10)    NULL,
    tipo_uniforme  VARCHAR(20)    NULL,
    genero         VARCHAR(50)    NULL,
    materia        VARCHAR(50)    NULL,
    PRIMARY KEY (codigo),
    CHECK (precio > 0),
    CHECK (stock >= 0),
    CHECK (tipo IN ('Uniforme', 'Libro', 'Libro de lectura', 'Libro de ejercicios'))
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
                                       cedula           VARCHAR(12)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    correo           VARCHAR(100)  NOT NULL,
    tipo_cliente     VARCHAR(30)   NOT NULL,
    PRIMARY KEY (cedula),
    CHECK (tipo_cliente IN ('Estudiante', 'Padre de familia', 'Profesor', 'Administrativo'))
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venta (
                                     id              INT          NOT NULL AUTO_INCREMENT,
                                     fecha           DATETIME     NOT NULL,
                                     cedula_cliente  VARCHAR(12)  NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (cedula_cliente) REFERENCES cliente (cedula)
    ) ENGINE=InnoDB;

-- Los detalles pertenecen a su venta (composición): si se borra la venta, se borran sus detalles.
CREATE TABLE IF NOT EXISTS detalle_venta (
                                             id               INT            NOT NULL AUTO_INCREMENT,
                                             id_venta         INT            NOT NULL,
                                             codigo_producto  VARCHAR(20)    NOT NULL,
    cantidad         INT            NOT NULL,
    subtotal         DECIMAL(12,2)  NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_venta) REFERENCES venta (id) ON DELETE CASCADE,
    FOREIGN KEY (codigo_producto) REFERENCES producto (codigo),
    CHECK (cantidad > 0)
    ) ENGINE=InnoDB;