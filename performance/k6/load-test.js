// Prueba de CARGA: el tráfico esperado (10 usuarios simultáneos) durante 1 minuto.
// Si se incumple algún umbral, k6 termina con error y el pipeline falla.
//   k6 run performance/k6/load-test.js
import { bookingJourney } from "./lib/booking.js";
import { buildSummary } from "./lib/summary.js";

export const options = {
  scenarios: {
    carga: {
      executor: "ramping-vus",
      stages: [
        { duration: "20s", target: 10 }, // subida
        { duration: "1m", target: 10 },  // carga sostenida
        { duration: "10s", target: 0 },  // bajada
      ],
    },
  },
  thresholds: {
    http_req_duration: ["p(95)<800", "p(99)<1500"],
    "http_req_duration{name:POST /booking}": ["p(95)<1000"],
    http_req_failed: ["rate<0.01"],
    checks: ["rate>0.99"],
  },
};

export default bookingJourney;
export const handleSummary = buildSummary("load");
