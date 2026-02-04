CREATE TABLE usuario (
    id_usuario SERIAL NOT NULL,
    nombres VARCHAR(70) NOT NULL,
    usuario VARCHAR(30) NOT NULL UNIQUE, 
    email VARCHAR(50) NOT NULL UNIQUE,
    contrasena TEXT NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_idusuario PRIMARY KEY (id_usuario)
);

CREATE TABLE tipo_contacto (
    id_tipo SERIAL NOT NULL,
    nombre VARCHAR(15) NOT NULL,
    CONSTRAINT pk_idtipo PRIMARY KEY (id_tipo)
);

CREATE TABLE estado (
    id_estado SERIAL NOT NULL,
    nombre VARCHAR(10) NOT NULL,
    CONSTRAINT pk_idestado PRIMARY KEY (id_estado)
);

CREATE TABLE contacto (
    id_contacto SERIAL NOT NULL,
    nombres VARCHAR(80) NOT NULL,
    telefono VARCHAR(10) NOT NULL,
    email VARCHAR(50) NOT NULL,
    empresa VARCHAR(50) DEFAULT '',
    ruc VARCHAR(13) DEFAULT '',
    favorito BOOLEAN DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_tipo INTEGER NOT NULL,
    id_estado INTEGER NOT NULL,
    id_usuario INTEGER NOT NULL,
    CONSTRAINT pk_idcontacto PRIMARY KEY (id_contacto),
    CONSTRAINT fk_idtipo FOREIGN KEY (id_tipo) REFERENCES tipo_contacto(id_tipo),
    CONSTRAINT fk_idestado FOREIGN KEY (id_estado) REFERENCES estado(id_estado),
    CONSTRAINT fk_idusuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);


INSERT INTO tipo_contacto (nombre) VALUES 
    ('Cliente'),
    ('Proveedor');


INSERT INTO estado (nombre) VALUES 
    ('Activo'),
    ('Inactivo');

-- Usuario de prueba (contraseña: admin123 encriptada en SHA-256)
-- Nota: La contraseña "admin123" encriptada es: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
INSERT INTO usuario (nombres, usuario, email, contrasena) VALUES 
    ('Administrador', 'admin', 'admin@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

INSERT INTO contacto (nombres, telefono, email, empresa, ruc, id_tipo, id_estado, id_usuario, favorito) VALUES 
    ('Jhonny Choez', '0954264990', 'jhonnychoez87@gmail.com', '', '1724567890001', 1, 1, 1, TRUE),
    ('Kelvin Moran', '0912345678', 'kelvinmoran@hotmail.com', 'Suministros Moran S.A.', '', 2, 1, 1, FALSE),
    ('Jandry Baque', '0987654321', 'jandry@gmail.com', '', '0921456789001', 1, 2, 1, TRUE),
    ('María Pérez', '0998877665', 'maria.perez@outlook.com', 'Distribuidora MP', '', 2, 1, 1, FALSE),
    ('Carlos Mendoza', '0923456789', 'carlos.m@yahoo.com', '', '0945678901234', 1, 1, 1, FALSE);


CREATE INDEX idx_contacto_usuario ON contacto(id_usuario);
CREATE INDEX idx_contacto_tipo ON contacto(id_tipo);
CREATE INDEX idx_contacto_estado ON contacto(id_estado);
CREATE INDEX idx_contacto_nombres ON contacto(nombres);
CREATE INDEX idx_usuario_email ON usuario(email);
CREATE INDEX idx_usuario_usuario ON usuario(usuario);

SELECT * FROM usuario;

SELECT 
    c.id_contacto,
    c.nombres,
    c.telefono,
    c.email,
    c.empresa,
    c.ruc,
    t.nombre AS tipo,
    e.nombre AS estado,
    u.nombres AS usuario,
    c.favorito
FROM contacto c
INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo
INNER JOIN estado e ON c.id_estado = e.id_estado
INNER JOIN usuario u ON c.id_usuario = u.id_usuario
ORDER BY c.nombres;

SELECT 
    u.nombres AS usuario,
    COUNT(c.id_contacto) AS total_contactos,
    SUM(CASE WHEN t.nombre = 'Cliente' THEN 1 ELSE 0 END) AS clientes,
    SUM(CASE WHEN t.nombre = 'Proveedor' THEN 1 ELSE 0 END) AS proveedores,
    SUM(CASE WHEN e.nombre = 'Activo' THEN 1 ELSE 0 END) AS activos,
    SUM(CASE WHEN e.nombre = 'Inactivo' THEN 1 ELSE 0 END) AS inactivos,
    SUM(CASE WHEN c.favorito = TRUE THEN 1 ELSE 0 END) AS favoritos
FROM usuario u
LEFT JOIN contacto c ON u.id_usuario = c.id_usuario
LEFT JOIN tipo_contacto t ON c.id_tipo = t.id_tipo
LEFT JOIN estado e ON c.id_estado = e.id_estado
GROUP BY u.id_usuario, u.nombres;