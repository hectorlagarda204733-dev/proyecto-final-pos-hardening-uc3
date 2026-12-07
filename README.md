# Avance proyecto final · Punto de venta (laboratorio)

Base: `Entrega_Pentesting/codigo_modificado` de UC2 (tres casos corregidos).
Proyecto 

Backend Java 21 / Spring Boot, frontend React / Vite, MySQL en Docker Compose.
La vulnerabilidad nueva V-04 se documenta en el informe: registro de
contraseñas en el log del login. Su corrección se realizó mediante PR.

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

## Alcance de las vulnerabilidades.

V-01: impedir autorregistro ADMIN. V-02: parametrizar la búsqueda de
usuarios. V-03: no aceptar precio/discount del cliente. V-04: no registrar
la contraseña en texto plano. 


## Problemas.
Dejé el README básico en la rama del PR #1. main aún no recibe ese cambio ni V-04 porque la protección exige aprobación de otra persona y como estoy yo solo, preferí no simularlo. 
