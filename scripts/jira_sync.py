"""
Sincroniza los resultados de Selenium con Jira Cloud.

Cada test empieza por el ID de su caso (tcNN_...), que en Jira es la etiqueta `tc-sel-NN`.

Si el caso FALLA:
  - el caso de prueba pasa a un estado abierto (p. ej. "En revisión");
  - si ya hay un Bug abierto con la etiqueta `auto-tc-sel-NN`, se le añade un comentario
    ("sigue reproduciéndose") con el enlace a la ejecución;
  - si no, se crea el Bug y se enlaza con el caso ("relates to").
Si el caso PASA:
  - el caso de prueba pasa a "Finalizado";
  - si tenía un Bug automático abierto, se comenta que ya no se reproduce y se cierra.

Uso:  python scripts/jira_sync.py selenium-tests/target/surefire-reports
Variables de entorno (GitHub Secrets): JIRA_BASE_URL, JIRA_EMAIL, JIRA_API_TOKEN, JIRA_PROJECT_KEY
Si faltan, el script no hace nada (así el pipeline funciona también en forks sin Jira).
"""
import base64
import glob
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET

BASE = os.getenv("JIRA_BASE_URL", "").rstrip("/")
EMAIL = os.getenv("JIRA_EMAIL", "")
TOKEN = os.getenv("JIRA_API_TOKEN", "")
PROJECT = os.getenv("JIRA_PROJECT_KEY", "")
RUN_URL = "{}/{}/actions/runs/{}".format(
    os.getenv("GITHUB_SERVER_URL", "https://github.com"),
    os.getenv("GITHUB_REPOSITORY", ""),
    os.getenv("GITHUB_RUN_ID", ""),
)
BROWSER = os.getenv("BROWSER", "chrome")


def jira(method, path, body=None):
    auth = base64.b64encode(f"{EMAIL}:{TOKEN}".encode()).decode()
    req = urllib.request.Request(
        BASE + path,
        method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Authorization": f"Basic {auth}", "Accept": "application/json",
                 "Content-Type": "application/json"},
    )
    # Un corte de red solo se reintenta en las consultas: repetir un POST podría duplicar bugs o comentarios
    attempts = 4 if method == "GET" else 1
    for attempt in range(1, attempts + 1):
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                raw = resp.read()
                return json.loads(raw) if raw else {}
        except urllib.error.HTTPError:
            raise   # Jira sí respondió: no es un problema de red
        except OSError as e:
            if attempt == attempts:
                raise
            print(f"  Sin conexión con Jira ({e}); reintento {attempt} de {attempts - 1}")
            time.sleep(5 * attempt)


def search(jql):
    q = urllib.parse.urlencode({"jql": jql, "fields": "summary", "maxResults": 1})
    issues = jira("GET", f"/rest/api/3/search/jql?{q}").get("issues", [])
    return issues[0]["key"] if issues else None


def adf(*paragraphs):
    """Atlassian Document Format: el formato de texto que exige la API v3."""
    return {"type": "doc", "version": 1, "content": [
        {"type": "paragraph", "content": [{"type": "text", "text": p}]} for p in paragraphs]}


def results(report_dir):
    """{TC-SEL-NN: (passed, clase, método, mensaje)}. Un caso parametrizado pasa solo si pasan todas sus filas."""
    out = {}
    for path in glob.glob(os.path.join(report_dir, "TEST-*.xml")):
        for case in ET.parse(path).getroot().iter("testcase"):
            m = re.match(r"tc(\d+)_", case.get("name", ""))
            if not m:
                continue
            tc = f"TC-SEL-{int(m.group(1)):02d}"
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if case.find("skipped") is not None:
                continue
            if problem is None:
                out.setdefault(tc, (True, case.get("classname"), case.get("name"), ""))
            else:
                msg = (problem.get("message") or problem.text or "").strip()[:1500]
                out[tc] = (False, case.get("classname"), case.get("name"), msg)
    return out


def transition(key, done):
    """Mueve la incidencia a un estado de categoría 'done' (done=True) o a uno abierto (done=False)."""
    current = jira("GET", f"/rest/api/3/issue/{key}?fields=status")["fields"]["status"]
    if (current["statusCategory"]["key"] == "done") == done:
        return None
    options = jira("GET", f"/rest/api/3/issue/{key}/transitions")["transitions"]
    wanted = [t for t in options if (t["to"]["statusCategory"]["key"] == "done") == done]
    # Para reabrir se prefiere "en curso / en revisión" antes que "por hacer"
    wanted.sort(key=lambda t: t["to"]["statusCategory"]["key"] != "indeterminate")
    if not wanted:
        print(f"  {key}: no hay transición disponible hacia {'done' if done else 'abierto'}")
        return None
    jira("POST", f"/rest/api/3/issue/{key}/transitions", {"transition": {"id": wanted[0]["id"]}})
    return wanted[0]["to"]["name"]


def main(report_dir):
    if not all([BASE, EMAIL, TOKEN, PROJECT]):
        print("Jira no configurado (faltan secrets): se omite la sincronización.")
        return

    found = results(report_dir)
    if not found:
        print("No hay resultados de tests con ID de caso.")
        return

    for tc, (passed, cls, name, msg) in sorted(found.items()):
        label = tc.lower()
        test_issue = search(f'project = {PROJECT} AND labels = "{label}" AND type != Bug')
        open_bug = search(f'project = {PROJECT} AND type = Bug AND labels = "auto-{label}" '
                          f'AND statusCategory != Done')
        detail = f"Test: {cls}.{name} · Navegador: {BROWSER}"
        log = [f"{tc}: {'pasa' if passed else 'FALLA'}"]

        if test_issue:
            moved = transition(test_issue, done=passed)
            if moved:
                log.append(f"{test_issue} → {moved}")

        if passed:
            if open_bug:
                jira("POST", f"/rest/api/3/issue/{open_bug}/comment",
                     {"body": adf("El test ya pasa: el fallo no se reproduce en CI.", detail,
                                  f"Ejecución: {RUN_URL}")})
                moved = transition(open_bug, done=True)
                log.append(f"bug {open_bug} comentado" + (f" y movido a {moved}" if moved else ""))
        elif open_bug:
            jira("POST", f"/rest/api/3/issue/{open_bug}/comment",
                 {"body": adf("El fallo sigue reproduciéndose en CI.", detail, msg, f"Ejecución: {RUN_URL}")})
            log.append(f"comentario añadido a {open_bug}")
        else:
            created = jira("POST", "/rest/api/3/issue", {"fields": {
                "project": {"key": PROJECT},
                "issuetype": {"name": "Bug"},
                "summary": f"[{tc}] Fallo automático: {name}",
                "labels": ["automated", "selenium", f"auto-{label}"],
                "description": adf(
                    "Bug creado automáticamente por GitHub Actions al fallar un test de Selenium.",
                    detail, f"Error: {msg}", f"Ejecución y capturas: {RUN_URL}",
                    "Pendiente de triage: confirmar si es un defecto de la app o un fallo del test."),
            }})
            key = created["key"]
            if test_issue:
                jira("POST", "/rest/api/3/issueLink", {"type": {"name": "Relates"},
                     "inwardIssue": {"key": key}, "outwardIssue": {"key": test_issue}})
            log.append(f"creado {key}" + (f" (enlazado a {test_issue})" if test_issue else ""))

        print(" · ".join(log))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "selenium-tests/target/surefire-reports")
