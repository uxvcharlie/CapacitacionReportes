# Reportes de capacitación

Aplicación de escritorio para un centro de capacitación profesional. Guarda los cursos y las matrículas en PostgreSQL y genera dos reportes con JasperReports desde una pantalla en JavaFX: uno con todas las matrículas y otro con las matrículas de un curso, buscado por su código.

Caso de estudio de la Evaluación Final del Corte III (faltantes), Programación de Aplicaciones de Escritorio, Universidad Americana.

![Pantalla principal](evidencias/04_pantalla_principal.png)

## Qué hace

La pantalla tiene dos acciones:

1. Generar reporte general: muestra todas las matrículas de todos los cursos, sin pedir ningún dato.
2. Generar reporte por curso: lee el código escrito (por ejemplo `CUR-001`), le quita los espacios de afuera, revisa que no esté vacío ni pase de 15 caracteres, comprueba en la base que el curso exista y tenga matrículas, y genera el reporte solo con ese curso.

Cada reporte se abre en el visor de JasperReports y también queda guardado como PDF en `reportes-generados/`.

## Tecnologías

| Herramienta | Versión | Para qué se usa |
|---|---|---|
| Java | 21 | Lenguaje |
| JavaFX | 21.0.6 | Pantalla (FXML y CSS) |
| Maven | 3.9 o superior | Dependencias y ejecución |
| PostgreSQL | 18 (probado) | Base de datos |
| Driver JDBC de PostgreSQL | 42.7.13 | `Connection` y `PreparedStatement` |
| JasperReports | 7.0.8 | Compilar, llenar y exportar los reportes |
| Jaspersoft Studio | 7.0.8 | Diseño de los `.jrxml` |

El enunciado dejaba escoger entre Hibernate y JDBC. Usé JDBC porque JasperReports llena los reportes con una `Connection` y la pantalla solo necesita dos consultas propias: buscar el curso por código y contar sus matrículas.

## Modelo de datos

Base `bdcapacitacion`, schema `academico`. Un curso puede tener cero o muchas matrículas y cada matrícula pertenece a un solo curso. Los datos del participante se guardan en la misma matrícula, como pide el enunciado, por eso el correo no es único: una persona puede estar en dos cursos.

```mermaid
erDiagram
    CURSOS ||--o{ MATRICULAS : "tiene"
    CURSOS {
        INTEGER id_curso PK "identity"
        VARCHAR codigo UK "15, NOT NULL"
        VARCHAR nombre "100, NOT NULL"
        INTEGER duracion_horas "NOT NULL, CHECK mayor que 0"
        NUMERIC precio "10.2, NOT NULL, CHECK mayor o igual a 0"
    }
    MATRICULAS {
        INTEGER id_matricula PK "identity"
        INTEGER id_curso FK "NOT NULL"
        VARCHAR participante "100, NOT NULL"
        VARCHAR correo "120, NOT NULL"
        DATE fecha_matricula "NOT NULL, DEFAULT CURRENT_DATE"
        NUMERIC monto_pagado "10.2, NOT NULL, CHECK mayor o igual a 0"
        VARCHAR estado "20, Activa, Finalizada o Cancelada"
    }
```

Datos de prueba que trae el script:

| Código | Curso | Horas | Precio | Matrículas | Monto pagado |
|---|---|---|---|---|---|
| CUR-001 | Excel avanzado para empresas | 20 | C$ 1,200.00 | 5 | C$ 5,000.00 |
| CUR-002 | Programación en Python | 40 | C$ 2,500.00 | 5 | C$ 9,250.00 |
| CUR-003 | Redes Cisco CCNA I | 60 | C$ 3,800.00 | 3 | C$ 9,500.00 |
| CUR-004 | Diseño gráfico con Canva | 16 | C$ 900.00 | 3 | C$ 1,350.00 |
| CUR-005 | Atención al cliente | 12 | C$ 600.00 | 2 | C$ 900.00 |
| CUR-006 | Inglés técnico para informática | 30 | C$ 1,500.00 | 0 | C$ 0.00 |

En total son 18 matrículas entre agosto y diciembre de 2026: 9 activas, 6 finalizadas y 3 canceladas, con pagos completos, parciales y en cero.

## Organización del proyecto

```
CapacitacionReportes/
├── pom.xml
├── db.properties.example            plantilla de la conexión (la real no se sube)
├── sql/
│   ├── bdcapacitacion.sql           base, schema, tablas, constraints y datos
│   └── verificacion_constraints.sql
├── src/main/java/
│   ├── module-info.java
│   └── com/uam/capacitacion/
│       ├── CapacitacionApplication.java
│       ├── controllers/             ReportesMatriculasController
│       ├── models/                  Curso, Matricula
│       ├── dao/                     ConexionBD, CursoDAO, MatriculaDAO
│       └── services/                ReporteService, CursoNoValidoException
├── src/main/resources/com/uam/capacitacion/
│   ├── reportes-matriculas.fxml
│   ├── estilos.css
│   └── reports/
│       ├── reporte_general_matriculas.jrxml
│       └── reporte_matriculas_por_curso.jrxml
└── evidencias/                      capturas, PDF y salidas de las pruebas
```

| Paquete | Qué hace |
|---|---|
| `controllers` | Lee el `TextField`, valida el código, lanza la generación en un `Task` y muestra los `Alert`. |
| `models` | Una clase por tabla. |
| `dao` | Abre la conexión y hace las consultas con `PreparedStatement`. Todo se cierra con try-with-resources. |
| `services` | Carga el `.jrxml`, lo compila una vez, lo llena con la conexión, lo exporta a PDF y abre el visor. |

## Instalación

Hace falta JDK 21, Maven y PostgreSQL corriendo en `localhost:5432`.

### 1. Crear la base de datos

```bash
psql -h localhost -U postgres -f sql/bdcapacitacion.sql
```

El script crea la base si no existe y vuelve a crear el schema `academico` cada vez, así que se puede correr varias veces. En pgAdmin o DataGrip las líneas que empiezan con `\` no funcionan: ahí se crea la base a mano (`CREATE DATABASE bdcapacitacion;`), se conecta a ella y se ejecuta el script desde la Parte 2.

Para revisar los constraints antes de usar la aplicación:

```bash
psql -h localhost -U postgres -d bdcapacitacion -f sql/verificacion_constraints.sql
```

Cada prueba que tiene que fallar va dentro de `BEGIN ... ROLLBACK`, entonces no deja nada guardado.

### 2. Configurar la conexión

Las credenciales no están en el código. Lo más simple es copiar la plantilla como `db.properties` en la raíz del proyecto (ese archivo está en `.gitignore`):

```bash
cp db.properties.example db.properties
```

```properties
db.url=jdbc:postgresql://localhost:5432/bdcapacitacion
db.user=postgres
db.password=tu_contraseña
```

También se pueden usar las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`, que tienen prioridad sobre el archivo. Si no se configura nada, la aplicación intenta la base local con el usuario `postgres` y sin contraseña.

### 3. Ejecutar

```bash
mvn clean javafx:run
```

En IntelliJ IDEA: File > Open, escoger la carpeta (la reconoce como proyecto Maven) y correr el goal `javafx:run` desde la ventana de Maven.

## Reportes

Los dos `.jrxml` se abrieron y se guardaron en Jaspersoft Studio 7.0.8, por eso tienen el formato que escribe Studio. Los dos usan la fuente DejaVu Sans. La dependencia `jasperreports-fonts` la trae dentro del proyecto, por eso las tildes y la ñ salen bien en el PDF aunque la computadora no tenga esa fuente instalada.

### Reporte general de matrículas

`reporte_general_matriculas.jrxml`, sin parámetros. Va en hoja horizontal porque tiene ocho columnas: número de matrícula, código y nombre del curso, participante, correo, fecha, monto pagado y estado. Está ordenado por nombre del curso, fecha e identificador (`ORDER BY c.nombre, m.fecha_matricula, m.id_matricula`). Al final muestra la cantidad total de matrículas y la suma de los montos pagados, contando todos los estados.

![Reporte general](evidencias/05_reporte_general_con_texto_en_el_campo.png)

### Reporte de matrículas por curso

`reporte_matriculas_por_curso.jrxml`.

| Parámetro | Tipo | Uso |
|---|---|---|
| `P_CODIGO_CURSO` | `java.lang.String` | Filtra por el código único del curso, no por `id_curso` |

```sql
WHERE c.codigo = $P{P_CODIGO_CURSO}
ORDER BY m.fecha_matricula, m.id_matricula
```

Con `$P{...}` JasperReports arma un `PreparedStatement` y manda el código como parámetro, sin pegarlo en el texto de la consulta. Desde Java se envía así:

```java
Map<String, Object> parametros = new HashMap<>();
parametros.put("P_CODIGO_CURSO", codigoCurso);
JasperFillManager.fillReport(reporte, parametros, conexion);
```

El encabezado muestra código, nombre, duración y precio del curso. Después van sus matrículas y al final la cantidad y la suma de lo pagado.

![Reporte por curso](evidencias/06_reporte_curso_CUR-001.png)

## Validaciones

| Lo que se escribe en el campo | Lo que muestra la aplicación |
|---|---|
| Nada, o solo espacios | Alert: hay que escribir el código |
| Más de 15 caracteres (`CUR-000000000001`) | Alert: el código no puede pasar de 15 caracteres |
| Un código que no existe (`CUR-999`) | Alert: no existe ningún curso con ese código |
| `CUR-006`, que no tiene matrículas | Alert: el curso existe pero no tiene matrículas |
| PostgreSQL apagado o datos de conexión malos | Alert de error de conexión; la aplicación sigue abierta |
| Falla de JasperReports | Alert de error al generar el reporte |
| `  CUR-001  ` con espacios a los lados | Se quitan los espacios y sale el reporte de CUR-001 |

El código se compara tal cual está en la base, igual que el `UNIQUE` de PostgreSQL. Por eso `cur-001` en minúsculas no encuentra el curso `CUR-001` y sale el Alert de curso inexistente.

El reporte general no lee el campo del código, así que funciona aunque el campo tenga cualquier cosa.

| Curso sin matrículas | Código demasiado largo | Error de conexión |
|---|---|---|
| ![Sin matrículas](evidencias/08_alerta_curso_sin_matriculas.png) | ![Largo](evidencias/11_alerta_codigo_demasiado_largo.png) | ![Conexión](evidencias/14_alerta_error_conexion.png) |

## Pruebas y evidencias

Todo está en [`evidencias/`](evidencias):

| Archivo | Qué demuestra |
|---|---|
| `01_estructura_tablas.txt` | Columnas, tipos, PK, FK, UNIQUE, CHECK y DEFAULT |
| `02_verificacion_constraints.txt` | FK, UNIQUE, los cuatro CHECK, el largo de 15, NOT NULL y DEFAULT probados |
| `03_comparacion_pdf_vs_psql.txt` | Los PDF tienen las mismas filas, orden, cantidad y suma que la consulta en psql |
| `04_pantalla_principal.png` | La pantalla con todos sus componentes |
| `05_reporte_general_con_texto_en_el_campo.png` | Reporte general con texto escrito en el campo |
| `06` y `07` | Reporte filtrado para CUR-001 y CUR-002 |
| `08_alerta_curso_sin_matriculas.png` | CUR-006 |
| `09` y `10` | Campo vacío y campo con solo espacios |
| `11_alerta_codigo_demasiado_largo.png` | Código de 16 caracteres |
| `12` y `13` | CUR-999 y cur-001 |
| `14` y `15` | Error de conexión desde los dos botones |
| `16` a `18` (PDF) | Reportes que generó la aplicación |
| `19` y `20` | Los dos `.jrxml` abiertos en Jaspersoft Studio 7.0.8, desde donde se guardaron |

Resultados contra PostgreSQL:

| Reporte | Matrículas | Suma de montos pagados |
|---|---|---|
| General | 18 | C$ 26,000.00 |
| CUR-001 | 5 | C$ 5,000.00 |
| CUR-002 | 5 | C$ 9,250.00 |

## Ramas

Cada parte se trabajó en su rama (`feature/base-de-datos`, `feature/acceso-datos`, `feature/reportes-jasper`, `feature/interfaz-javafx` y `docs/evidencias-y-readme`) y se fue uniendo a `develop`. La versión entregada está en `main`.

## Autor

Carlos Rafael Umaña Vásquez
