# Registro de cambios

Todos los cambios importantes de este proyecto se documentan en este archivo.

El formato se basa en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y el proyecto usa [Versionado Semántico](https://semver.org/lang/es/).

## [2.1.1] - 2026-12-16

### Agregado
- `README.md` incluye el enlace del repositorio en GitHub (https://github.com/JPalexo/proyectoUII).

### Cambiado
- `docs/Informe_diagnostico.pdf` actualizado: la sección 8 registra el estado de cada defecto encontrado
  y la sección 9 el resultado de la verificación de la aplicación migrada.

### Corregido
- El alta de artículos guardaba la fecha de salida un día antes (2026-12-01 → 2026-11-30)
  porque `f:convertDateTime` usa UTC por omisión. `web.xml` ahora define el parámetro
  `jakarta.faces.DATETIMECONVERTER_DEFAULT_TIMEZONE_IS_SYSTEM_TIMEZONE` = `true`, así que los convertidores
  de fecha usan la zona horaria del servidor. Las vistas no cambian.
- El código original compensaba ese error solo en la modificación: `Articulo.modificar()` sumaba un día
  a la fecha antes de guardarla. Con la zona horaria del servidor ese ajuste sobraba (2026-12-05 → 2026-12-06),
  así que se quitó junto con los dos `System.out.println` de depuración que lo acompañaban.
- El botón de exportación del catálogo se veía cortado ("EXPORTAR A C…") porque el estilo `submit2` usa una imagen
  de fondo de 88 px. Ahora dice "Exportar" y su `title` es "Exportar el catálogo a CSV". `estilos.css` no cambia.

## [2.1.0] - 2026-12-16

### Agregado
- Exportación del catálogo a CSV: botón "Exportar a CSV" debajo de la tabla de `consultarCatalogo.xhtml`,
  visible para todos los usuarios (con o sin sesión). Descarga `catalogo_AAAAMMDD.csv` con los artículos activos
  (los mismos que muestra el catálogo) y las columnas Clave, Nombre, Marca, Categoría, Precio, Existencia,
  Fecha de salida, Requisitos de hardware, Requisitos de software y Descripción.
- `modelo.ExportadorCSV`: genera el texto CSV (separador coma, fin de línea CRLF, UTF-8 con BOM, comillas según
  RFC 4180, precio con dos decimales y punto, fecha `yyyy-MM-dd`). No depende de JSF.
- `modelo.jbs.ExportacionCatalogo` (`oExportacion`, CDI `@RequestScoped`): acción `exportar()` que escribe el
  archivo en la respuesta como `text/csv` y muestra un mensaje si ocurre un error.
- Pruebas unitarias de `ExportadorCSV` (`ExportadorCSVTest`): BOM y encabezado, artículo simple, campos con coma,
  comillas y saltos de línea, formato de precio y fecha, campos nulos, varios artículos y arreglo vacío o nulo.
- Prueba de integración `ExportadorCSVIT`: exporta los 4 artículos activos de la BD con los acentos correctos.
- Sección "Exportar el catálogo a CSV" en el README (botón, quién lo usa y formato del archivo).

## [2.0.1] - 2026-12-16

### Agregado
- Prueba de integración `ClienteIT`: `Cliente.buscarCvePwd()` encuentra al cliente `opp026` con su contraseña.

### Corregido
- Las imágenes con ruta relativa (`images/...`, `imagenes/SW0000N.jpg`) se piden dentro de `/faces/` y
  Faces 4.1 respondía con error 500 (JSF 2.1 las pasaba al servlet por defecto). Nuevo filtro
  `modelo.filtro.FiltroRecursos` (`/faces/*`) que reenvía los archivos `.jpg`, `.jpeg`, `.gif`, `.png`, `.css`,
  `.js` e `.ico` a su ruta real. Las vistas no cambian.
- El alta y la baja de artículos convertían la fecha con el patrón `YYYY-MM-dd` (año de la semana), por lo que
  algunas fechas se guardaban con otro año (2026-12-01 → 2025-12-27). Ahora usan `yyyy-MM-dd`.
- Con un usuario o contraseña incorrectos, el login navegaba a un resultado inexistente (`failure`) sin avisar
  nada. `LoginJB.login()` ahora se queda en la página de login con el mensaje "Usuario o contraseña incorrectos"
  (o "No fue posible iniciar sesión, intente más tarde" si ocurre un error), y `login.xhtml` muestra los mensajes
  con `<h:messages>` debajo del botón.
- `login.xhtml` tenía el atributo `rendered` en los dos `<f:validateLength>`, que no es válido ahí y generaba un
  `SEVERE` en el registro del servidor en cada visita. Se quitó (los validadores funcionan igual).
- `sql/llenado.sql` insertaba el cliente de prueba con la clave `opp`, que no existe en la tabla `usuario`
  (violaba la llave foránea), por lo que el cliente `opp026` no podía iniciar sesión. Ahora usa `opp026`.
  README actualizado con los usuarios de prueba.

## [2.0.0] - 2026-12-16

### Agregado
- `pom.xml` de Maven: empaquetado `war` (`proyectoUII.war`), UTF-8, compilación con `release 17`,
  API `jakarta.jakartaee-web-api` 11.0.0 (provided), controlador `org.postgresql:postgresql` 42.7.15,
  JUnit 5 y los plugins war, surefire y failsafe.
- `WEB-INF/faces-config.xml` vacío, versión 4.1 (la navegación sigue siendo implícita).
- `WEB-INF/beans.xml` (CDI 4.1, `bean-discovery-mode="annotated"`).
- `WEB-INF/glassfish-web.xml` con la ruta de la aplicación `/proyectoUII`.
- `sql/00_crear_bd.sql`: crea el rol `usrtiendasw` y la base de datos `tiendasw` (LATIN1, `C`, `template0`)
  para PostgreSQL 16; se ejecuta antes de `creacion.sql` y `llenado.sql`.
- Pruebas unitarias con JUnit 5 (`mvn test`): validadores `ValidarUsuarioNombre`, `ValidarUsuarioPsswd` y
  `ValidarFechaSalida` (casos válidos e inválidos) y el bean `Identificado` (sin usuario, administrador y cliente).
- Pruebas de integración contra PostgreSQL (`*IT.java`, se ejecutan con `mvn verify` mediante failsafe):
  `Articulo.buscarTodos()` con los artículos de `llenado.sql` y `Usuario.buscarCvePwd()` con contraseña correcta y errónea.
- `README.md` con requisitos, creación de la BD, compilación, pruebas, despliegue en GlassFish 8,
  usuarios de prueba y estructura del proyecto.
- `docs/Informe_diagnostico.pdf`: diagnóstico y plan de migración.
- `.gitattributes` que marca los PDF y el proyecto de Visual Paradigm como binarios, para que Git no
  modifique sus saltos de línea.

### Cambiado
- Estructura de carpetas de Maven: `proyectoUII/src/java` → `src/main/java`, `proyectoUII/web` → `src/main/webapp`.
- Scripts de base de datos: `script/` → `sql/`.
- Diagramas: `VP/` → `diagramas/vp/` e `imagenes/` → `diagramas/imagenes/`.
- Imports `javax.faces.*` y `javax.servlet.*` → `jakarta.faces.*` y `jakarta.servlet.*` en validadores,
  `LoginJB` y `FiltroAcceso` (las anotaciones `javax.faces.bean` se reemplazan aparte).
- `AccesoDatos`: `Class.forName(...).newInstance()`, obsoleto desde Java 9, → `getDeclaredConstructor().newInstance()`.
- Managed beans de JSF (`@ManagedBean`, `javax.faces.bean.*Scoped`) → beans CDI con `@Named` y
  `jakarta.enterprise.context.RequestScoped`/`SessionScoped`, con los mismos nombres EL
  (`oConsArticulos`, `oLogin`, `oEdicion`, `oIdentificado`).
- `LoginJB` recibe `Identificado` con `@Inject` y le asigna el usuario, en lugar de crearlo con `new`
  y guardarlo con `session.setAttribute`; `logout()` sigue invalidando la sesión.
- `web.xml` de la versión 3.0 (Java EE) a la 6.1 (Jakarta EE): `jakarta.faces.PROJECT_STAGE` y
  `jakarta.faces.webapp.FacesServlet`; se conservan el mapeo `/faces/*`, la página de bienvenida y los 30 min de sesión.
- Espacios de nombres de las 14 vistas XHTML: `http://java.sun.com/jsf/html|core|facelets` →
  `jakarta.faces.html|core|facelets` y `http://java.sun.com/jsp/jstl/core` → `jakarta.tags.core`.
  El contenido y el diseño de las vistas no cambian.

### Corregido
- Al cerrar sesión, la página de respuesta seguía mostrando "Bienvenido" y "Logout": con CDI el bean de sesión
  `Identificado` sigue activo hasta el final de la petición. `logout()` ahora le quita el usuario antes de invalidar
  la sesión, como pasaba con JSF 2.1.

### Eliminado
- `build.xml` y `nbproject/` (proyecto Ant de NetBeans), reemplazados por `pom.xml`.
- `src/conf/MANIFEST.MF` (ahora lo genera Maven).
- `META-INF/context.xml`, propio de Tomcat (GlassFish lo ignora; la ruta la fija `glassfish-web.xml`).

## [1.0.0] - 2012

### Agregado
- Proyecto original `proyectoUII` de 2012 (NetBeans + Ant, JSF 2.1, Java 1.6, Tomcat), importado tal cual:
  código fuente (`src/`), vistas y recursos web (`web/`), configuración de NetBeans (`nbproject/`) y `build.xml`.
- Scripts de base de datos de PostgreSQL (`script/creacion.sql` y `script/llenado.sql`).
- Proyecto de Visual Paradigm (`VP/proyecto JSF UII.vpp`) e imágenes de los diagramas (`imagenes/`).
- `.gitignore` para excluir carpetas generadas (`build/`, `dist/`, `target/`) y la configuración privada de NetBeans.
