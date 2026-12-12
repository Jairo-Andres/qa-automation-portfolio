// Prueba de ESTRÉS: sube por escalones hasta 3 veces la carga normal para ver
// en qué punto empieza a degradarse la API. Umbrales más amplios que en la de carga.
// restful-booker es un servicio público y gratuito: la carga se mantiene moderada a propósito.
//   k6 run performance/k6/stress-test.js
import { bookingJourney } from "./lib/booking.js";
import { buildSummary } from "./lib/summary.js";

export const options = {
  scenarios: {
    estres: {
      executor: "ramping-vus",
      stages: [
        { duration: "20s", target: 10 },
        { duration: "30s", target: 10 },
        { duration: "20s", target: 20 },
        { duration: "30s", target: 20 },
        { duration: "20s", target: 30 },
        { duration: "30s", target: 30 },
        { duration: "20s", target: 0 },  // recuperación
      ],
    },
  },
  thresholds: {
    http_req_duration: ["p(95)<1500"],
    http_req_failed: ["rate<0.05"],
    checks: ["rate>0.95"],
  },
};

export default bookingJourney;
export const handleSummary = buildSummary("stress");
