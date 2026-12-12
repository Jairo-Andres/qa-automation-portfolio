"""
Sincroniza los resultados de Selenium con Jira Cloud.

Por cada test fallido (el método empieza por tcNN, p. ej. tc04_...):
  1. Busca el caso de prueba en Jira por la etiqueta `tc-sel-NN`.
  2. Si ya hay un Bug abierto con la etiqueta `auto-tc-sel-NN`, le añade un comentario
     ("sigue reproduciéndose") con el enlace a la ejecución.
  3. Si no, crea el Bug y lo enlaza con el caso de prueba ("relates to").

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
    with urllib.request.urlopen(req, timeout=30) as resp:
        raw = resp.read()
        return json.loads(raw) if raw else {}


def search(jql):
    q = urllib.parse.urlencode({"jql": jql, "fields": "summary", "maxResults": 1})
    issues = jira("GET", f"/rest/api/3/search/jql?{q}").get("issues", [])
    return issues[0]["key"] if issues else None


def adf(*paragraphs):
    """Atlassian Document Format: el formato de texto que exige la API v3."""
    return {"type": "doc", "version": 1, "content": [
        {"type": "paragraph", "content": [{"type": "text", "text": p}]} for p in paragraphs]}


def failed_tests(report_dir):
    for path in glob.glob(os.path.join(report_dir, "TEST-*.xml")):
        for case in ET.parse(path).getroot().iter("testcase"):
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is None:
                continue
            m = re.match(r"tc(\d+)_", case.get("name", ""))
            if m:
                msg = (problem.get("message") or problem.text or "").strip()
                yield f"TC-SEL-{int(m.group(1)):02d}", case.get("classname"), case.get("name"), msg[:1500]


def main(report_dir):
    if not all([BASE, EMAIL, TOKEN, PROJECT]):
        print("Jira no configurado (faltan secrets): se omite la sincronización.")
        return

    seen = set()
    for tc, cls, name, msg in failed_tests(report_dir):
        if tc in seen:          # un test parametrizado puede fallar varias veces
            continue
        seen.add(tc)
        label = tc.lower()
        test_issue = search(f'project = {PROJECT} AND labels = "{label}" AND type != Bug')
        open_bug = search(f'project = {PROJECT} AND type = Bug AND labels = "auto-{label}" '
                          f'AND statusCategory != Done')
        detail = f"Test: {cls}.{name} · Navegador: {BROWSER}"

        if open_bug:
            jira("POST", f"/rest/api/3/issue/{open_bug}/comment",
                 {"body": adf("El fallo sigue reproduciéndose en CI.", detail, msg, f"Ejecución: {RUN_URL}")})
            print(f"{tc}: comentario añadido a {open_bug}")
            continue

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
        print(f"{tc}: creado {key}" + (f" (enlazado a {test_issue})" if test_issue else ""))

    if not seen:
        print("Sin fallos: nada que sincronizar con Jira.")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "selenium-tests/target/surefire-reports")
