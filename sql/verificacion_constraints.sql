-- =====================================================================
-- Verificación de integridad referencial y constraints
-- psql -h localhost -U postgres -d bdcapacitacion -f sql/verificacion_constraints.sql
-- Cada prueba que debe fallar va en su propia transacción con ROLLBACK,
-- así no queda ningún dato de prueba guardado.
-- =====================================================================
\set ON_ERROR_STOP off

\echo '== Conteos =='
SELECT (SELECT COUNT(*) FROM academico.cursos)     AS cursos,
       (SELECT COUNT(*) FROM academico.matriculas) AS matriculas;

\echo '== Matrículas por curso (incluye cursos sin matrículas) =='
SELECT c.codigo, c.nombre, COUNT(m.id_matricula) AS matriculas,
       COALESCE(SUM(m.monto_pagado), 0) AS monto_pagado
FROM academico.cursos c
LEFT JOIN academico.matriculas m ON m.id_curso = c.id_curso
GROUP BY c.id_curso, c.codigo, c.nombre
ORDER BY c.codigo;

\echo '== Matrículas por estado =='
SELECT estado, COUNT(*) FROM academico.matriculas GROUP BY estado ORDER BY estado;

\echo '== 1. FK: matrícula con un curso que no existe (debe fallar) =='
BEGIN;
INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado)
VALUES (999, 'Prueba', 'prueba@correo.com', 100, 'Activa');
ROLLBACK;

\echo '== 2. UNIQUE: código de curso repetido (debe fallar) =='
BEGIN;
INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio)
VALUES ('CUR-001', 'Curso repetido', 10, 100);
ROLLBACK;

\echo '== 3. CHECK: duración en cero (debe fallar) =='
BEGIN;
INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio)
VALUES ('CUR-900', 'Curso sin horas', 0, 100);
ROLLBACK;

\echo '== 4. CHECK: precio negativo (debe fallar) =='
BEGIN;
INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio)
VALUES ('CUR-901', 'Curso con precio negativo', 10, -1);
ROLLBACK;

\echo '== 5. CHECK: monto pagado negativo (debe fallar) =='
BEGIN;
INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado)
VALUES (1, 'Prueba', 'prueba@correo.com', -50, 'Activa');
ROLLBACK;

\echo '== 6. CHECK: estado fuera del catálogo (debe fallar) =='
BEGIN;
INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado)
VALUES (1, 'Prueba', 'prueba@correo.com', 100, 'Pendiente');
ROLLBACK;

\echo '== 7. VARCHAR(15): código de 16 caracteres (debe fallar) =='
BEGIN;
INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio)
VALUES ('CUR-000000000001', 'Código largo', 10, 100);
ROLLBACK;

\echo '== 8. NOT NULL: matrícula sin participante (debe fallar) =='
BEGIN;
INSERT INTO academico.matriculas (id_curso, correo, monto_pagado, estado)
VALUES (1, 'prueba@correo.com', 100, 'Activa');
ROLLBACK;

\echo '== 9. FK: borrar un curso que tiene matrículas (debe fallar) =='
BEGIN;
DELETE FROM academico.cursos WHERE codigo = 'CUR-001';
ROLLBACK;

\echo '== 10. DEFAULT: matrícula sin fecha toma CURRENT_DATE (debe funcionar) =='
BEGIN;
INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado)
VALUES (1, 'Prueba fecha', 'prueba@correo.com', 100, 'Activa')
RETURNING id_matricula, fecha_matricula, fecha_matricula = CURRENT_DATE AS es_hoy;
ROLLBACK;

\echo '== Conteos después de las pruebas (deben ser los mismos) =='
SELECT (SELECT COUNT(*) FROM academico.cursos)     AS cursos,
       (SELECT COUNT(*) FROM academico.matriculas) AS matriculas;
