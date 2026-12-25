"""Convierte el informe JSON de OWASP ZAP en una tabla Markdown para el resumen de GitHub Actions.

Uso: python scripts/zap_summary.py security-tests/reports/zap.json
"""
import json
import os
import sys
from pathlib import Path

RISKS = {"3": "🔴 Alto", "2": "🟠 Medio", "1": "🟡 Bajo", "0": "🔵 Informativo"}


def build_summary(path: str) -> str:
    title = "## 🛡️ Seguridad (OWASP ZAP)\n\n"
    if not Path(path).exists():
        return title + f"⚠️ No se generó el informe `{path}`.\n"
    report = json.loads(Path(path).read_text(encoding="utf-8"))
    alerts = [alert for site in report.get("site", []) for alert in site["alerts"]]
    if not alerts:
        return title + "✅ Sin hallazgos.\n"
    alerts.sort(key=lambda alert: -int(alert["riskcode"]))
    rows = [f"| {'⚪ Falso positivo' if a['confidence'] == '0' else RISKS[a['riskcode']]} | {a['name']} | {a['count']} |" for a in alerts]
    return title + "| Riesgo | Hallazgo | Casos |\n|---|---|---:|\n" + "\n".join(rows) + "\n"


if __name__ == "__main__":
    summary = build_summary(sys.argv[1])
    target = os.environ.get("GITHUB_STEP_SUMMARY")
    if target:
        with open(target, "a", encoding="utf-8") as f:
            f.write(summary + "\n")
    else:
        print(summary)
