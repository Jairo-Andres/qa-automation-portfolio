# Seguridad con OWASP ZAP

Escaneo de seguridad de la API de reservas con [OWASP ZAP](https://www.zaproxy.org/). Ataca una **copia local y desechable** de restful-booker en Docker, nunca la versión pública: un escaneo activo envía peticiones maliciosas y solo se debe lanzar contra sistemas propios o con permiso.

## Qué hace

1. Lee [openapi.yaml](openapi.yaml) para conocer las rutas y sus datos.
2. Usa las credenciales de demostración para llegar también a lo que exige sesión.
3. **Análisis pasivo:** revisa cabeceras y respuestas.
4. **Análisis activo:** prueba inyecciones, rutas manipuladas y otros ataques conocidos.
5. Genera un informe. Si hay un hallazgo de **riesgo alto**, el pipeline falla.

El plan completo está en [zap.yaml](zap.yaml).

## Ejecución

Desde la raíz del repositorio, con Docker:

```bash
docker compose run --rm security
```

Informe: `security-tests/reports/zap.html`. En GitHub Actions, la tabla de hallazgos está en el resumen y el informe en *Artifacts* (`security-report`).

## Límites

ZAP encuentra fallos técnicos conocidos, pero no entiende las reglas de negocio. Que cualquiera pueda leer los mensajes de los huéspedes ([BUG-17](../docs/BUGS.md)) lo encontró un test funcional, no un escáner.
