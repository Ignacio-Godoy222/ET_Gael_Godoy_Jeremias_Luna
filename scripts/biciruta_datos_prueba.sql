USE biciruta;

-- Clientes de prueba
INSERT INTO cliente (nombre_completo, telefono)
VALUES ('Ana Pérez Soto', '912345678');

INSERT INTO cliente (nombre_completo, telefono)
VALUES ('Luis Rojas Díaz', '987654321');

-- Bicicletas urbanas
INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('U104', 1, 'Oxford', 'City 7', 2022, 1,
     NULL, 0, 7, NULL, NULL);

INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('U105', 1, 'Bianchi', 'Brera', 2020, 1,
     NULL, 0, 3, NULL, NULL);

-- Bicicletas de montaña
INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('M001', 2, 'Trek', 'Fuel EX', 2023, 1,
     NULL, 0, NULL, 'Doble', NULL);

INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('M002', 2, 'Giant', 'Talon', 2019, 1,
     NULL, 0, NULL, 'Rígida', NULL);

-- Bicicletas eléctricas
INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('E032', 3, 'Xiaomi', 'Qicycle', 2021, 1,
     NULL, 0, NULL, NULL, 32);

INSERT INTO bicicleta
(codigo, id_tipo, marca, modelo, anio, id_estado,
 id_cliente, dias_arriendo, cambios, suspension, autonomia_km)
VALUES
    ('E100', 3, 'Specialized', 'Turbo Vado', 2024, 1,
     NULL, 0, NULL, NULL, 100);