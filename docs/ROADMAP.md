# Próximos pasos

Mejoras previstas, con el motivo y lo que hace falta para abordarlas. Nada de esta página está implementado todavía.

## 1. Pipeline en Azure DevOps

**Objetivo:** ejecutar la suite de Cucumber también en Azure Pipelines y ver los resultados en su pestaña *Tests*. GitHub Actions seguiría siendo el pipeline principal y Jira, el gestor de casos y bugs.

**Diseño previsto**
1. `azure-pipelines.yml` en este repositorio, con un agente `ubuntu-latest` y Java 21.
2. `mvn test` en `bdd-tests/`, sin repetir las demás suites.
3. `PublishTestResults@2` con los XML de Surefire.
4. Reporte HTML de Cucumber como artefacto.

**Requisitos**
- Una organización de Azure DevOps conectada a este repositorio.
- Activar el [nivel gratuito de agentes](https://learn.microsoft.com/en-us/azure/devops/pipelines/licensing/concurrent-jobs?view=azure-devops): un trabajo en paralelo y 1.800 minutos al mes. La documentación pide vincular una suscripción de Azure.

**A tener en cuenta:** Azure DevOps [ya no permite crear proyectos públicos](https://learn.microsoft.com/en-us/azure/devops/organizations/projects/public-projects-retirement?view=azure-devops), así que los resultados se mostrarían aquí con capturas.

## 2. Appium

**Objetivo:** automatizar en Java un subconjunto de los casos móviles (login y compra) sobre la misma app, para comparar ambos enfoques como ya se hace con Playwright y Selenium.

**Requisito:** reutilizar el emulador del job de Maestro para no duplicar tiempo de CI.
