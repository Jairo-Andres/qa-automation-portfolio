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

Con eso, después de cada run de Selenium (desde el job de Chrome), [scripts/jira_sync.py](../../scripts/jira_sync.py):
- **test que pasa:** mueve el caso a *Finalizado*; si tenía un bug automático abierto, lo comenta y lo cierra;
- **test que falla:** mueve el caso a *En revisión*; comenta en el bug abierto de ese caso o, si no hay, crea uno con el error, el navegador y el enlace a la ejecución, y lo enlaza con el caso.

La transición se elige por categoría de estado (abierto / finalizado), así que funciona con cualquier flujo de trabajo.

Sin los secrets el paso se omite y el pipeline funciona igual.

## 3. Evidencias
![Lista de Jira](img/jira-lista.png)

![Resumen de Actions](img/actions-resumen.png)

![Comentario automático en un bug](img/jira-comentario-bug.png)
