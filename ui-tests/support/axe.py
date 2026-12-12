"""Auditoría de accesibilidad con axe-core (el motor de Deque usado por Lighthouse y las DevTools).

axe-core se instala con npm (`npm ci`) y se inyecta en la página con Playwright.
Se comprueban las reglas de WCAG 2.1 niveles A y AA.
"""
import json
from pathlib import Path

from playwright.sync_api import Page

AXE_JS = Path(__file__).resolve().parents[2] / "node_modules" / "axe-core" / "axe.min.js"
REPORT_DIR = Path("reports") / "accessibility"
WCAG_TAGS = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"]
BLOCKING = {"critical", "serious"}


def audit(page: Page, name: str, tags: list[str] | None = None) -> list[dict]:
    """Ejecuta axe sobre la página actual (por defecto, reglas WCAG A/AA), guarda el JSON y devuelve las violaciones."""
    if not AXE_JS.exists():
        raise RuntimeError("Falta axe-core: ejecuta `npm ci` en la raíz del proyecto")
    page.add_script_tag(path=str(AXE_JS))
    result = page.evaluate(
        "tags => axe.run(document, { runOnly: { type: 'tag', values: tags } })", tags or WCAG_TAGS
    )
    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    (REPORT_DIR / f"{name}.json").write_text(
        json.dumps(result["violations"], indent=2, ensure_ascii=False), encoding="utf-8"
    )
    return result["violations"]


def blocking(violations: list[dict]) -> list[dict]:
    """Solo las de impacto crítico o grave, que impiden o dificultan mucho el uso."""
    return [v for v in violations if v.get("impact") in BLOCKING]


def describe(violations: list[dict]) -> str:
    lines = []
    for v in violations:
        targets = ", ".join(str(n["target"][0]) for n in v["nodes"][:3])
        lines.append(f"- [{v['impact']}] {v['id']}: {v['help']} ({len(v['nodes'])} elementos; p. ej. {targets})")
    return "\n".join(lines) or "(ninguna)"
