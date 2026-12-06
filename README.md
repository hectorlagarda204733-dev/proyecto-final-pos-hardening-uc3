# Punto de Venta · proyecto final

Proyecto de laboratorio con Java 21, Spring Boot, React, Vite y MySQL.

## Iniciar en local

1. Copiar `.env.example` a `.env` y definir contraseñas **de prueba** para
   `MYSQL_ROOT_PASSWORD` y `MYSQL_APP_PASSWORD`.
2. Ejecutar `docker compose up --build -d`.
3. Abrir `http://127.0.0.1:5183` o consultar
   `http://127.0.0.1:8180/api/salud`.
4. Detener con `docker compose down`.

El proyecto conserva vulnerabilidades y cuentas de ejemplo conocidas.
**No usar con datos reales ni desplegar en internet.**
