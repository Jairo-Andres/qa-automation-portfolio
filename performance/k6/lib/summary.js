// Resumen al terminar: consola, JSON y una tabla Markdown para el resumen de GitHub Actions.
import { textSummary } from "https://jslib.k6.io/k6-summary/0.1.0/index.js";

const fmt = (ms) => (ms === undefined ? "-" : `${Math.round(ms)} ms`);

export function buildSummary(name) {
  return (data) => {
    const m = data.metrics;
    const d = m.http_req_duration.values;
    const thresholds = Object.entries(m)
      .flatMap(([metric, v]) =>
        Object.entries(v.thresholds || {}).map(([rule, r]) => `| \`${metric}\` | \`${rule}\` | ${r.ok ? "✅" : "❌"} |`)
      );
    const md = [
      `## ⚡ Rendimiento (k6) · ${name}`,
      "",
      `**${m.http_reqs.values.count} peticiones** · ${m.http_reqs.values.rate.toFixed(1)} req/s · ` +
        `máx. ${m.vus_max.values.max} usuarios virtuales · ` +
        `errores ${(m.http_req_failed.values.rate * 100).toFixed(2)} % · ` +
        `checks ${(m.checks.values.rate * 100).toFixed(2)} %`,
      "",
      "| Media | Mediana | p(90) | p(95) | Máx. |",
      "|---:|---:|---:|---:|---:|",
      `| ${fmt(d.avg)} | ${fmt(d.med)} | ${fmt(d["p(90)"])} | ${fmt(d["p(95)"])} | ${fmt(d.max)} |`,
      "",
      "| Métrica | Umbral | Resultado |",
      "|---|---|:---:|",
      ...thresholds,
      "",
    ].join("\n");
    return {
      stdout: textSummary(data, { indent: " ", enableColors: true }),
      [`reports/k6-${name}-summary.json`]: JSON.stringify(data, null, 2),
      [`reports/k6-${name}-summary.md`]: md,
    };
  };
}
