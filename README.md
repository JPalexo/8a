# proyectoUII — Tienda de software SOFT W-LEARN

Aplicación web de 2012 hecha con JSF (catálogo de software con login de administrador para
agregar, modificar y dar de baja artículos), migrada de NetBeans/Ant + JSF 2.1 + Java 1.6 + Tomcat a
**Maven + Jakarta EE 11 (Faces 4.1, CDI 4.1) + Java 17 + GlassFish 8**, sin cambios de comportamiento.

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

Hay dos errores esperados que vienen de los scripts originales y no afectan a la aplicación:
`creacion.sql` intenta crear otra vez el usuario `usrtiendasw` (ya lo creó `00_crear_bd.sql`) y
`llenado.sql` intenta insertar el cliente `opp`, que no existe en la tabla `usuario`.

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

El usuario `opp026` (tipo cliente) también está en el script, pero no puede iniciar sesión porque
su registro en la tabla `cliente` no se inserta (ver el segundo error esperado del paso 1).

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
    │   └── filtro/               filtro de acceso (no registrado, igual que en 2012)
    ├── main/webapp/              vistas XHTML, plantillas Facelets, CSS, JS e imágenes
    │   └── WEB-INF/              web.xml, faces-config.xml, beans.xml, glassfish-web.xml
    └── test/java/                pruebas unitarias e integración (JUnit 5)
```
