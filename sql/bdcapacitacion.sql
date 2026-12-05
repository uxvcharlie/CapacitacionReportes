-- =====================================================================
-- Práctica integradora: Gestión de cursos y matrículas
-- Base de datos: bdcapacitacion   Schema: academico
--
-- Cómo ejecutarlo:
--   psql -h localhost -U postgres -f sql/bdcapacitacion.sql
--
-- En pgAdmin o DataGrip: crear primero la base con el CREATE DATABASE
-- de la parte 1, conectarse a bdcapacitacion y ejecutar desde la parte 2
-- (las líneas que empiezan con \ solo funcionan en psql).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Parte 1. Base de datos (solo se crea si no existe)
-- ---------------------------------------------------------------------
SELECT 'CREATE DATABASE bdcapacitacion ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'bdcapacitacion')
\gexec

\c bdcapacitacion

-- ---------------------------------------------------------------------
-- Parte 2. Schema y tablas
-- ---------------------------------------------------------------------
DROP SCHEMA IF EXISTS academico CASCADE;
CREATE SCHEMA academico;

CREATE TABLE academico.cursos (
    id_curso       INTEGER GENERATED ALWAYS AS IDENTITY,
    codigo         VARCHAR(15)   NOT NULL,
    nombre         VARCHAR(100)  NOT NULL,
    duracion_horas INTEGER       NOT NULL,
    precio         NUMERIC(10,2) NOT NULL,
    CONSTRAINT pk_cursos PRIMARY KEY (id_curso),
    CONSTRAINT uq_cursos_codigo UNIQUE (codigo),
    CONSTRAINT ck_cursos_duracion CHECK (duracion_horas > 0),
    CONSTRAINT ck_cursos_precio CHECK (precio >= 0)
);

-- Los datos del participante se guardan en la matrícula (así lo pide el
-- enunciado para no agregar una tabla de participantes). Por eso el correo
-- no es UNIQUE: una misma persona puede matricularse en varios cursos.
CREATE TABLE academico.matriculas (
    id_matricula    INTEGER GENERATED ALWAYS AS IDENTITY,
    id_curso        INTEGER       NOT NULL,
    participante    VARCHAR(100)  NOT NULL,
    correo          VARCHAR(120)  NOT NULL,
    fecha_matricula DATE          NOT NULL DEFAULT CURRENT_DATE,
    monto_pagado    NUMERIC(10,2) NOT NULL,
    estado          VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_matriculas PRIMARY KEY (id_matricula),
    CONSTRAINT fk_matriculas_curso FOREIGN KEY (id_curso)
        REFERENCES academico.cursos (id_curso),
    CONSTRAINT ck_matriculas_monto CHECK (monto_pagado >= 0),
    CONSTRAINT ck_matriculas_estado CHECK (estado IN ('Activa', 'Finalizada', 'Cancelada'))
);

-- ---------------------------------------------------------------------
-- Parte 3. Datos de prueba
-- 6 cursos (CUR-006 no tiene matrículas) y 18 matrículas
-- ---------------------------------------------------------------------
INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio) VALUES
    ('CUR-001', 'Excel avanzado para empresas',     20, 1200.00),  -- 1
    ('CUR-002', 'Programación en Python',           40, 2500.00),  -- 2
    ('CUR-003', 'Redes Cisco CCNA I',               60, 3800.00),  -- 3
    ('CUR-004', 'Diseño gráfico con Canva',         16,  900.00),  -- 4
    ('CUR-005', 'Atención al cliente',              12,  600.00),  -- 5
    ('CUR-006', 'Inglés técnico para informática',  30, 1500.00);  -- 6 (sin matrículas)

INSERT INTO academico.matriculas (id_curso, participante, correo, fecha_matricula, monto_pagado, estado) VALUES
    (1, 'Valeria Muñoz Castillo',   'valeria.munoz@correo.com',    '2026-08-03', 1200.00, 'Finalizada'),
    (2, 'Diego Alemán Rocha',       'diego.aleman@correo.com',     '2026-08-10', 2500.00, 'Finalizada'),
    (1, 'José Ramón Téllez',        'jose.tellez@correo.com',      '2026-08-12',  600.00, 'Cancelada'),
    (3, 'Andrea Solís Peña',        'andrea.solis@correo.com',     '2026-08-20', 3800.00, 'Finalizada'),
    (2, 'Kevin Ñurinda Báez',       'kevin.nurinda@correo.com',    '2026-09-01', 1250.00, 'Activa'),
    (4, 'Fernanda López Ruiz',      'fernanda.lopez@correo.com',   '2026-09-07',  900.00, 'Finalizada'),
    (1, 'Luis Ángel Obando',        'luis.obando@correo.com',      '2026-09-15', 1200.00, 'Finalizada'),
    (5, 'Gabriela Herrera Sáenz',   'gabriela.herrera@correo.com', '2026-09-22',  600.00, 'Finalizada'),
    (3, 'Marcos Vílchez Duarte',    'marcos.vilchez@correo.com',   '2026-10-05', 1900.00, 'Activa'),
    (2, 'Valeria Muñoz Castillo',   'valeria.munoz@correo.com',    '2026-10-13', 2500.00, 'Activa'),
    (4, 'Ernesto Jarquín Mora',     'ernesto.jarquin@correo.com',  '2026-10-19',    0.00, 'Cancelada'),
    (1, 'Camila Ortega Rivas',      'camila.ortega@correo.com',    '2026-10-26',  800.00, 'Activa'),
    (5, 'Ricardo Zelaya Gómez',     'ricardo.zelaya@correo.com',   '2026-11-02',  300.00, 'Activa'),
    (2, 'Sofía Espinoza Lara',      'sofia.espinoza@correo.com',   '2026-11-09',  500.00, 'Cancelada'),
    (3, 'Daniel Matamoros Pérez',   'daniel.matamoros@correo.com', '2026-11-16', 3800.00, 'Activa'),
    (4, 'Andrea Solís Peña',        'andrea.solis@correo.com',     '2026-11-23',  450.00, 'Activa'),
    (1, 'Pablo Cruz Mendoza',       'pablo.cruz@correo.com',       '2026-11-30', 1200.00, 'Activa'),
    (2, 'Isabel Castro Úbeda',      'isabel.castro@correo.com',    '2026-12-02', 2500.00, 'Activa');
