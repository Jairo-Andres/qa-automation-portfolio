# Gestión en Jira

Los casos de prueba y los bugs del proyecto se gestionan en un proyecto de **Jira Cloud (plan Free)**.

## 1. Crear el proyecto e importar
1. Crear un proyecto de software tipo **Scrum** con clave `QA`.
2. *Filters → Import issues from CSV* (o *Configuración del sistema → Importación externa → CSV*):
   - [test-cases.csv](test-cases.csv) → 12 casos de prueba (tipo *Task*, etiqueta `test-case`).
   - [bugs.csv](bugs.csv) → 5 bugs (3 de API, 2 de UI).
   - Mapear `Summary`, `Issue Type`, `Priority`, `Labels` y `Description` a sus campos.
3. Enlazar a mano cada bug con su caso (*relates to*): BUG-04 ↔ TC-SEL-11 y BUG-05 ↔ TC-SEL-12. Esos dos bugs traen la etiqueta `auto-tc-sel-NN`, así el pipeline comenta en ellos en vez de crear duplicados.
4. Copiar las claves `QA-n` asignadas en [../TRAZABILIDAD.md](../TRAZABILIDAD.md).

Flujo de estados usado: **Por hacer → En curso → Listo** para casos; los bugs se cierran cuando el test de `KnownBugsTest` pasa.

## 2. Conectar GitHub Actions
Crear un token en <https://id.atlassian.com/manage-profile/security/api-tokens> y añadir en el repo
*Settings → Secrets and variables → Actions*:

| Secret | Ejemplo |
|---|---|
| `JIRA_BASE_URL` | `https://<tu-sitio>.atlassian.net` |
| `JIRA_EMAIL` | correo de la cuenta de Atlassian |
| `JIRA_API_TOKEN` | el token creado |
| `JIRA_PROJECT_KEY` | `QA` |

Con eso, cuando un test de Selenium falla, [scripts/jira_sync.py](../../scripts/jira_sync.py):
- crea un **Bug** con el error, el navegador y el enlace a la ejecución (capturas en *Artifacts*), y lo enlaza con el caso de prueba;
- si ya hay un bug abierto para ese caso, solo añade un comentario, para no duplicar.

Sin los secrets el paso se omite y el pipeline funciona igual.

## 3. Evidencias
Capturas del tablero, de un caso y de un bug creado automáticamente: `docs/jira/img/` *(pendiente de añadir)*.
