# proyectoUII — Tienda de software SOFT W-LEARN

Aplicación web de 2012 hecha con JSF (catálogo de software con login de administrador para
agregar, modificar y dar de baja artículos), migrada de NetBeans/Ant + JSF 2.1 + Java 1.6 + Tomcat a
**Maven + Jakarta EE 11 (Faces 4.1, CDI 4.1) + Java 17 + GlassFish 8**, sin cambios de comportamiento.

Repositorio: https://github.com/JPalexo/proyectoUII

El diagnóstico y el plan de migración están en [`docs/Informe_diagnostico.pdf`](docs/Informe_diagnostico.pdf)
y el detalle de los cambios en [`CHANGELOG.md`](CHANGELOG.md).

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 para ejecutar GlassFish 8 (el código se compila con `release 17`) |
| Maven | 3.9 o superior |
| PostgreSQL | 16 |
| GlassFish | 8.0.5 (puerto HTTP 8081 en este proyecto; por omisión es 8080) |

## 1. Crear la base de datos

Los scripts están en `sql/`. `creacion.sql` y `llenado.sql` son los originales de 2012
(`llenado.sql` está en ISO-8859-1, por eso la BD usa LATIN1).

```bash
# Como superusuario: crea el rol usrtiendasw y la BD tiendasw (LATIN1)
psql -h localhost -U postgres -f sql/00_crear_bd.sql

# Como usrtiendasw (contraseña: usrtiendasw): tablas y datos
psql -h localhost -U usrtiendasw -d tiendasw -f sql/creacion.sql
PGCLIENTENCODING=LATIN1 psql -h localhost -U usrtiendasw -d tiendasw -f sql/llenado.sql
```

En Windows (PowerShell), antes del último comando: `$env:PGCLIENTENCODING = "LATIN1"`.

Hay un error esperado que viene del script original y no afecta a la aplicación:
`creacion.sql` intenta crear otra vez el usuario `usrtiendasw` (ya lo creó `00_crear_bd.sql`).

## 2. Compilar y probar

```bash
mvn clean package   # genera target/proyectoUII.war y ejecuta las pruebas unitarias
mvn test            # solo pruebas unitarias
mvn verify          # unitarias + integración (*IT.java); requiere PostgreSQL con la BD tiendasw
```

## 3. Desplegar en GlassFish 8

Con el dominio encendido (`asadmin start-domain domain1`), cualquiera de estas opciones:

- Copiar `target/proyectoUII.war` a `glassfish/domains/domain1/autodeploy/`.
- `asadmin deploy target/proyectoUII.war`

La ruta de la aplicación (`/proyectoUII`) la fija `WEB-INF/glassfish-web.xml`.

URL: <http://localhost:8081/proyectoUII/>

## Usuarios de prueba

Los del script original `llenado.sql`:

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `123456` | Administrador (agrega, modifica y da de baja artículos) |
| `opp026` | `123456` | Cliente (ve el catálogo con los campos de compra y el botón "Enviar") |

## Exportar el catálogo a CSV

En la página del catálogo (enlace "Consultar catálogo" del menú, `consultarCatalogo.xhtml`), debajo de la tabla, está el botón
**"Exportar"** (al pasar el ratón dice "Exportar el catálogo a CSV"). Lo puede usar cualquier visitante, haya iniciado sesión o no, y descarga el archivo
`catalogo_AAAAMMDD.csv` (con la fecha del día).

Formato del archivo:

- Solo los artículos **activos** (los que no están dados de baja), los mismos que muestra el catálogo.
- Columnas: Clave, Nombre, Marca, Categoría, Precio, Existencia, Fecha de salida, Requisitos de hardware,
  Requisitos de software y Descripción.
- Separador **coma** y fin de línea CRLF; los campos con comas, comillas o saltos de línea van entre comillas
  (las comillas internas se duplican, según RFC 4180).
- Codificación **UTF-8 con BOM**, para que Excel muestre bien los acentos.
- Precio con dos decimales y punto (`3000.00`); fecha en formato `AAAA-MM-DD`.

El texto lo genera `modelo.ExportadorCSV` (sin dependencias de JSF, con pruebas en `ExportadorCSVTest`) y la
descarga la hace el bean `oExportacion` (`modelo.jbs.ExportacionCatalogo`).

## Estructura

```
├── pom.xml
├── CHANGELOG.md
├── sql/                          scripts de PostgreSQL (00_crear_bd, creacion, llenado)
├── diagramas/
│   ├── vp/                       proyecto de Visual Paradigm
│   └── imagenes/                 diagramas exportados
├── docs/Informe_diagnostico.pdf  diagnóstico y plan de migración
└── src/
    ├── main/java/modelo/         clases del modelo y acceso a datos (JDBC)
    │   ├── jbs/                  beans CDI usados por las vistas
    │   ├── validadores/          validadores de Faces
    │   └── filtro/               filtro de imágenes dentro de /faces/ y filtro de acceso (no registrado, igual que en 2012)
    ├── main/webapp/              vistas XHTML, plantillas Facelets, CSS, JS e imágenes
    │   └── WEB-INF/              web.xml, faces-config.xml, beans.xml, glassfish-web.xml
    └── test/java/                pruebas unitarias e integración (JUnit 5)
```
