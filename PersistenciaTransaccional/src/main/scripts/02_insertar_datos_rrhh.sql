USE recursos_humanos;

-- 1. PAISES 
INSERT INTO PAISES (pais_nombre) VALUES
('Colombia'),
('México'),
('Argentina'),
('Chile'),
('España');

-- 2. CARGOS 
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) VALUES
('Gerente General', 12000000.00, 18000000.00),
('Director de Tecnología', 8500000.00, 12500000.00),
('Ingeniero de Software Senior', 5500000.00, 8500000.00),
('Analista de Recursos Humanos', 3200000.00, 4800000.00),
('Desarrollador Backend Junior', 2800000.00, 4200000.00);


-- 3. CIUDADES 
INSERT INTO CIUDADES (ciud_pais_ID, ciud_nombre) VALUES
(1, 'Medellín'),
(1, 'Bogotá'),
(2, 'Ciudad de México'),
(3, 'Buenos Aires'),
(5, 'Madrid');


-- 4. LOCALIZACIONES 
INSERT INTO LOCALIZACIONES (localiz_ciudad_ID, localiz_direccion) VALUES
(1, 'Carrera 43A # 1-50, El Poblado, Medellín'),
(2, 'Calle 72 # 10-07, Chapinero, Bogotá'),
(3, 'Av. Paseo de la Reforma 222, CDMX'),
(4, 'Av. Corrientes 1234, Buenos Aires'),
(5, 'Paseo de la Castellana 95, Madrid');


-- 5. DEPARTAMENTOS 
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES
('Dirección Ejecutiva', 1),
('Ingeniería y Desarrollo', 1),
('Gestión Humana', 2),
('Infraestructura y Cloud', 3),
('Operaciones Internacionales', 5);


-- 6. EMPLEADOS 
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID, empl_estado) VALUES
('Carlos', 'Andrés', 'carlos.mendoza@empresa.com', '1982-04-15', 15000000.00, 10.00, 1, NULL, 1, 'ACTIVO'),
('Laura', 'Sofía', 'laura.gomez@empresa.com', '1988-09-22', 9800000.00, 5.00, 2, 1, 2, 'ACTIVO'),
('Mateo', 'Alejandro', 'mateo.rojas@empresa.com', '1994-02-10', 6800000.00, 0.00, 3, 2, 2, 'ACTIVO'),
('Valentina', NULL, 'valentina.torres@empresa.com', '1992-11-30', 3900000.00, 2.50, 4, 1, 3, 'ACTIVO'),
('Santiago', 'Felipe', 'santiago.castro@empresa.com', '1998-07-18', 3400000.00, 0.00, 5, 2, 2, 'ACTIVO');


-- 7. HISTORICO 
INSERT INTO HISTORICO (emphist_empl_ID, emphist_fecha_retiro, emphist_cargo_ID, emphist_dpto_ID) VALUES
(2, '2023-05-31', 3, 2),
(3, '2024-01-15', 5, 2),
(4, '2023-11-30', 4, 5),
(5, '2025-02-28', 5, 4),
(1, '2021-12-31', 2, 1);