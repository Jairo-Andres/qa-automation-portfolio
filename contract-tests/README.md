# Pruebas de contrato con Pact

Comprueban que una web y la API de reservas **siguen entendiéndose** sin tener que desplegar las dos juntas. Es útil con microservicios: si el equipo de la API cambia un campo que la web usa, se detecta antes de publicar.

```
Consumidor (cliente de la web)  ──genera──▶  contrato  ──se verifica contra──▶  Proveedor (API)
   tests/consumer.test.js              pacts/*.json                      tests/provider.test.js
```

- **Consumidor:** [BookingClient](src/bookingClient.js), un cliente pequeño como el que tendría la web de un hotel.
- **Proveedor:** [restful-booker](https://github.com/mwinteringham/restful-booker), en una copia local.

## Casos

| Caso | Qué acuerda el contrato |
|---|---|
| TC-CON-01 y 02 | Iniciar sesión devuelve un token, o un motivo si las credenciales fallan |
| TC-CON-03 | Crear una reserva devuelve su identificador y sus datos |
| TC-CON-04 y 05 | Consultar una reserva devuelve sus datos, o `404` si no existe |
| TC-CON-06 y 07 | Cancelar exige el token; sin él responde `403` |

## En qué se diferencia de un test de API

[REST Assured](../api-tests/rest-assured/) comprueba si la API **funciona bien**. El contrato solo recoge **lo que este cliente necesita**, con tipos y formatos en lugar de valores fijos. Por eso acepta que la API añada campos.

Se comprobó con copias modificadas de la API:

| Cambio en la API | Contrato |
|---|---|
| Añadir un campo nuevo | ✅ Compatible |
| Llamar `accessToken` al `token` | ❌ Se detecta |
| Devolver el precio como texto | ❌ Se detecta |
| Permitir cancelar sin sesión | ❌ Se detecta |

El contrato recoge el comportamiento real, incluidas dos respuestas ya registradas como [BUG-02 y BUG-03](../docs/BUGS.md). Si se corrigen, el contrato fallará y habrá que acordar el cambio.

## Ejecución

Con Docker, desde la raíz del repositorio:

```bash
docker compose run --rm contract
```

Sin Docker (Node.js 22+ y la API en `http://localhost:3001`):

```bash
cd contract-tests
npm ci
npm test
```

En un equipo real el contrato se compartiría con un *Pact Broker*. Aquí las dos partes están en el mismo repositorio y basta con el archivo.
