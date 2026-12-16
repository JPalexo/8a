/* Crea el rol y la base de datos de la aplicacion (PostgreSQL 16).
   Ejecutar como superusuario (postgres) ANTES de creacion.sql y llenado.sql:
     psql -h localhost -U postgres -f sql/00_crear_bd.sql
   Despues, como usrtiendasw y sobre la BD tiendasw:
     psql -h localhost -U usrtiendasw -d tiendasw -f sql/creacion.sql
     (con PGCLIENTENCODING=LATIN1) psql -h localhost -U usrtiendasw -d tiendasw -f sql/llenado.sql
   La BD usa LATIN1 porque los scripts originales de 2012 estan en ISO-8859-1. */

CREATE ROLE usrtiendasw WITH LOGIN PASSWORD 'usrtiendasw';

CREATE DATABASE tiendasw
    WITH OWNER = usrtiendasw
    ENCODING = 'LATIN1'
    LC_COLLATE = 'C'
    LC_CTYPE = 'C'
    TEMPLATE = template0;
