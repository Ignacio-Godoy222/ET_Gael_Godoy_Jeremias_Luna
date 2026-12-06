biciruta_mysql.sl

CREATE DATABASE IF NOT EXISTS biciruta
CHARACTER SET utf8 COLLATE utf8_spanish_ci;
USE biciruta;

-- Tabla tipo de bicicleta
CREATE TABLE tipo_bicicleta (
                                id_tipo INT NOT NULL,
                                descripcion VARCHAR(30) NOT NULL,
                                CONSTRAINT pk_tipo_bicicleta PRIMARY KEY (id_tipo),
                                CONSTRAINT uq_tipo_bicicleta_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

-- Tabla estado de bicicleta
CREATE TABLE estado_bicicleta (
                                  id_estado INT NOT NULL,
                                  descripcion VARCHAR(30) NOT NULL,
                                  CONSTRAINT pk_estado_bicicleta PRIMARY KEY (id_estado),
                                  CONSTRAINT uq_estado_bicicleta_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

-- Tabla cliente
CREATE TABLE cliente (
                         id INT NOT NULL AUTO_INCREMENT,
                         nombre_completo VARCHAR(80) NOT NULL,
                         telefono CHAR(9) NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (id),
                         CONSTRAINT ck_cliente_telefono CHECK (CHAR_LENGTH(telefono) = 9)
) ENGINE=InnoDB;

-- Tabla bicicleta
CREATE TABLE bicicleta (
                           codigo CHAR(4) NOT NULL,
                           id_tipo INT NOT NULL,
                           marca VARCHAR(40) NOT NULL,
                           modelo VARCHAR(40) NOT NULL,
                           anio INT NOT NULL,
                           id_estado INT NOT NULL,
                           id_cliente INT NULL,
                           dias_arriendo INT NOT NULL DEFAULT 0,
                           cambios INT NULL,
                           suspension VARCHAR(20) NULL,
                           autonomia_km INT NULL,

                           CONSTRAINT pk_bicicleta PRIMARY KEY (codigo),

                           CONSTRAINT fk_bicicleta_tipo
                               FOREIGN KEY (id_tipo)
                                   REFERENCES tipo_bicicleta (id_tipo),

                           CONSTRAINT fk_bicicleta_estado
                               FOREIGN KEY (id_estado)
                                   REFERENCES estado_bicicleta (id_estado),

                           CONSTRAINT fk_bicicleta_cliente
                               FOREIGN KEY (id_cliente)
                                   REFERENCES cliente (id),

                           CONSTRAINT ck_bicicleta_codigo CHECK (CHAR_LENGTH(codigo) = 4),
                           CONSTRAINT ck_bicicleta_anio CHECK (anio BETWEEN 2015 AND 2026),
                           CONSTRAINT ck_bicicleta_dias CHECK (dias_arriendo >= 0),
                           CONSTRAINT ck_bicicleta_cambios CHECK (cambios BETWEEN 1 AND 7),
                           CONSTRAINT ck_bicicleta_suspension CHECK (suspension IN ('Rígida', 'Delantera', 'Doble')),
                           CONSTRAINT ck_bicicleta_autonomia CHECK (autonomia_km BETWEEN 20 AND 120)
) ENGINE=InnoDB;

-- Tipos de bicicleta
INSERT INTO tipo_bicicleta VALUES (1, 'Urbana');
INSERT INTO tipo_bicicleta VALUES (2, 'Montaña');
INSERT INTO tipo_bicicleta VALUES (3, 'Eléctrica');

-- Estados de bicicleta
INSERT INTO estado_bicicleta VALUES (1, 'Disponible');
INSERT INTO estado_bicicleta VALUES (2, 'Arrendada');
INSERT INTO estado_bicicleta VALUES (3, 'En mantención');


