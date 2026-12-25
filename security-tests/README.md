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

## Resultado y revisión de los hallazgos

Un escáner da pistas, no conclusiones. El primer escaneo envió más de 5.000 peticiones y marcó dos riesgos altos, que se revisaron a mano:

| Hallazgo de ZAP | Riesgo inicial | Revisión |
|---|---|---|
| *SQL Injection* en `/booking/{id}` | Alto | **Falso positivo.** La API guarda los datos en memoria, sin SQL, y convierte el identificador con `parseInt`: `1" AND "1"="1"` y `1" AND "1"="2"` devuelven la misma reserva. Se excluye solo en esa ruta |
| *Authentication Credentials Captured* | Alto | **Propio del entorno.** Son las credenciales de demostración que añade este plan, por HTTP y dentro de la red de Docker. Pasa a informativo |
| Cabecera `X-Powered-By` y falta `X-Content-Type-Options` | Bajo | Mejora recomendable: revela la tecnología y permite que el navegador adivine el tipo de contenido |

El escaneo también recibió respuestas `500`. Al reproducirlas salió [OBS-06](../docs/BUGS.md#obs-06--buscar-reservas-con-una-fecha-no-válida-devuelve-500): buscar con una fecha no válida.

Para que un verde signifique algo, el pipeline comprueba además que la API ha recibido al menos 500 peticiones.

## Límites

ZAP encuentra fallos técnicos conocidos, pero no entiende las reglas de negocio. Que cualquiera pueda leer los mensajes de los huéspedes ([BUG-17](../docs/BUGS.md)) lo encontró un test funcional, no un escáner.
