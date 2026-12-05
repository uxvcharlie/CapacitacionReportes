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

