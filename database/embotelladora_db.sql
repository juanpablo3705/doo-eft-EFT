CREATE DATABASE IF NOT EXISTS embotelladora_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE embotelladora_db;

CREATE TABLE IF NOT EXISTS productos (
    codigo VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_unitario DOUBLE NOT NULL,
    stock INT NOT NULL,
    volumen_ml INT NOT NULL
);

CREATE TABLE IF NOT EXISTS bebida_carbonatada (
    producto_codigo VARCHAR(20) PRIMARY KEY,
    nivel_gasificacion DOUBLE NOT NULL,
    sabor VARCHAR(60) NOT NULL,
    envase_retornable BOOLEAN NOT NULL,
    CONSTRAINT fk_carbonatada_producto
        FOREIGN KEY (producto_codigo) REFERENCES productos(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bebida_natural (
    producto_codigo VARCHAR(20) PRIMARY KEY,
    porcentaje_fruta DOUBLE NOT NULL,
    contiene_conservantes BOOLEAN NOT NULL,
    CONSTRAINT fk_natural_producto
        FOREIGN KEY (producto_codigo) REFERENCES productos(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS agua_embotellada (
    producto_codigo VARCHAR(20) PRIMARY KEY,
    tipo_agua VARCHAR(30) NOT NULL,
    origen VARCHAR(80) NOT NULL,
    CONSTRAINT fk_agua_producto
        FOREIGN KEY (producto_codigo) REFERENCES productos(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS clientes (
    rut VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS despachos (
    numero_despacho VARCHAR(20) PRIMARY KEY,
    fecha VARCHAR(20) NOT NULL,
    cliente_rut VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT fk_despacho_cliente
        FOREIGN KEY (cliente_rut) REFERENCES clientes(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS detalle_despacho (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_despacho VARCHAR(20) NOT NULL,
    producto_codigo VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DOUBLE NOT NULL,
    CONSTRAINT fk_detalle_despacho
        FOREIGN KEY (numero_despacho) REFERENCES despachos(numero_despacho)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_codigo) REFERENCES productos(codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

INSERT IGNORE INTO productos (codigo, tipo, nombre, precio_unitario, stock, volumen_ml) VALUES
    ('B001', 'CARBONATADA', 'Cola clásica', 1200, 500, 500),
    ('B002', 'CARBONATADA', 'Naranja', 1100, 300, 500),
    ('B003', 'NATURAL', 'Jugo de manzana', 1500, 200, 1000),
    ('B004', 'AGUA', 'Agua mineral', 800, 1000, 600);

INSERT IGNORE INTO bebida_carbonatada (producto_codigo, nivel_gasificacion, sabor, envase_retornable) VALUES
    ('B001', 3.5, 'Cola', TRUE),
    ('B002', 3.0, 'Naranja', FALSE);

INSERT IGNORE INTO bebida_natural (producto_codigo, porcentaje_fruta, contiene_conservantes) VALUES
    ('B003', 80.0, FALSE);

INSERT IGNORE INTO agua_embotellada (producto_codigo, tipo_agua, origen) VALUES
    ('B004', 'Mineral', 'Cordillera de los Andes');

INSERT IGNORE INTO clientes (rut, nombre, direccion, telefono) VALUES
    ('76.123.456-7', 'Distribuidora Central Ltda.', 'Av. Providencia 1234, Santiago', '+56 9 8765 4321'),
    ('77.987.654-3', 'Supermercados del Sur S.A.', 'Calle O''Higgins 450, Concepción', '+56 9 7654 3210');
