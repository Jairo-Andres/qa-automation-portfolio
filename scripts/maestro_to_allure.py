"""Convierte el reporte JUnit de Maestro en resultados de Allure.

Allure puede leer JUnit directamente, pero solo muestra nombre y estado. Con este paso los flujos
móviles aparecen agrupados por épica y funcionalidad, con severidad e historial, como el resto de suites.

Uso: python3 scripts/maestro_to_allure.py <carpeta_destino> <reporte.xml> [<reporte.xml> ...]
"""
import datetime
import hashlib
import json
import os
import sys
import uuid
import xml.etree.ElementTree as ET

EPIC = "Móvil · Maestro"


def to_millis(timestamp):
    """'2026-07-27T10:54:35' (hora local) → milisegundos; None si no viene en el reporte."""
    if not timestamp:
        return None
    return int(datetime.datetime.fromisoformat(timestamp).timestamp() * 1000)


def convert(case):
    name = case.get("name", "")
    classname = case.get("classname", "")
    props = {p.get("name"): p.get("value") for p in case.iter("property")}
    problem = case.find("failure")
    if problem is None:
        problem = case.find("error")

    result = {
        "uuid": str(uuid.uuid4()),
        "historyId": hashlib.md5(f"maestro:{case.get('id') or name}".encode()).hexdigest(),
        "name": name,
        "fullName": f"{classname}.{case.get('id') or name}",
        "status": "passed" if problem is None else "failed",
        "stage": "finished",
        "labels": [{"name": key, "value": value} for key, value in {
            "epic": EPIC,
            "feature": classname.split(".")[-1],
            "suite": classname,
            "severity": props.get("severity", "normal"),
            "owner": "Jairo Sierra",
            "framework": "maestro",
        }.items()],
    }
    start = to_millis(case.get("timestamp"))
    if start is not None:
        result["start"] = start
        result["stop"] = start + int(float(case.get("time") or 0) * 1000)
    if problem is not None:
        message = (problem.get("message") or problem.text or "").strip()
        # La clase va en la traza: allure/categories.json la usa para reconocer los bugs conocidos
        result["statusDetails"] = {"message": message, "trace": f"{message}\n{classname}"}
    return result


def main(target, reports):
    os.makedirs(target, exist_ok=True)
    total = 0
    for report in reports:
        if not os.path.exists(report):
            print(f"No existe {report}: se omite.")
            continue
        for case in ET.parse(report).getroot().iter("testcase"):
            result = convert(case)
            with open(os.path.join(target, f"{result['uuid']}-result.json"), "w", encoding="utf-8") as f:
                json.dump(result, f, ensure_ascii=False)
            total += 1
    print(f"{total} resultados de Maestro convertidos en {target}")


if __name__ == "__main__":
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2:])
