# Proyecto final · Punto de venta (laboratorio)

Base: `Entrega_Pentesting/codigo_modificado` de UC2 (tres casos corregidos).
Proyecto académico **solo para pruebas locales**; otras rutas del POS
siguen siendo vulnerables. No exponerlo a internet ni usar datos reales.
`database/seed.sql` contiene usuarios y contraseñas ficticias conocidas;
**no son credenciales seguras**.

Backend Java 21 / Spring Boot, frontend React / Vite, MySQL en Docker Compose.
La vulnerabilidad nueva V-04 se documenta en el informe: registro de
contraseñas en el log del login. La rama y el PR de corrección se
documentan en el informe, junto con su estado real.

## Ejecutar localmente

1. Copiar `.env.example` a `.env` y asignar contraseñas de laboratorio
   diferentes y temporales a `MYSQL_ROOT_PASSWORD` y `MYSQL_APP_PASSWORD`.
   `.env` está ignorado por Git.
2. `docker compose up --build -d` (solo puertos de localhost).
3. `GET http://127.0.0.1:8180/api/salud` y abrir
   `http://127.0.0.1:5183/registro`.
4. Detener con `docker compose down`. No borrar volúmenes sin necesitarlo.

## Integración y despliegue

- `.github/workflows/ci.yml`: pruebas Maven, compilación frontend y
  `npm audit` en cada PR.
- `.github/workflows/codeql.yml`: SAST de Java y JavaScript.
- `.github/workflows/staging.yml`: **ensayo de despliegue** que construye
  y valida Docker Compose sin exponer servicios ni usar credenciales reales.
  Producción requiere infraestructura, HTTPS, aprobación externa y secretos.
- `main` debe recibir cambios por PR. Un solo propietario **no puede
  aprobar sus propios PR**; el informe registra esa limitación.

## Alcance honesto

V-01: impedir autorregistro ADMIN. V-02: parametrizar la búsqueda de
usuarios. V-03: no aceptar precio/discount del cliente. V-04: no registrar
la contraseña en texto plano. Permanecen otros hallazgos deliberados:
contraseñas de usuarios en claro, endpoints de configuración, pagos,
autorización insuficiente y más SQLi. **No es una aplicación lista para
producción**, aunque se haya reforzado el repositorio y el pipeline.
