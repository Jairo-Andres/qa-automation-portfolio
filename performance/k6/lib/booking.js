// Flujo de usuario compartido por las pruebas de carga y de estrés.
import http from "k6/http";
import { check, group, sleep } from "k6";

export const BASE_URL = __ENV.BASE_URL || "https://restful-booker.herokuapp.com";
const JSON_HEADERS = { "Content-Type": "application/json", Accept: "application/json" };

function newBooking() {
  const id = `${__VU}-${__ITER}-${Date.now()}`;
  return {
    firstname: `K6-${id}`,
    lastname: "Performance",
    totalprice: Math.floor(Math.random() * 500) + 50,
    depositpaid: true,
    bookingdates: { checkin: "2027-03-01", checkout: "2027-03-05" },
    additionalneeds: "Breakfast",
  };
}

/** Un usuario crea una reserva, la consulta y la busca por nombre. */
export function bookingJourney() {
  const booking = newBooking();
  let bookingId;

  group("crear reserva", () => {
    const res = http.post(`${BASE_URL}/booking`, JSON.stringify(booking), {
      headers: JSON_HEADERS,
      tags: { name: "POST /booking" },
    });
    check(res, {
      "crear: status 200": (r) => r.status === 200,
      "crear: devuelve bookingid": (r) => r.status === 200 && r.json("bookingid") > 0,
    });
    if (res.status === 200) bookingId = res.json("bookingid");
  });

  if (bookingId) {
    group("consultar reserva", () => {
      const res = http.get(`${BASE_URL}/booking/${bookingId}`, {
        headers: { Accept: "application/json" },
        tags: { name: "GET /booking/{id}" },
      });
      check(res, {
        "consultar: status 200": (r) => r.status === 200,
        "consultar: datos correctos": (r) => r.status === 200 && r.json("firstname") === booking.firstname,
      });
    });
  }

  group("buscar por nombre", () => {
    const res = http.get(`${BASE_URL}/booking?firstname=${booking.firstname}`, {
      tags: { name: "GET /booking?firstname" },
    });
    check(res, { "buscar: status 200": (r) => r.status === 200 });
  });

  sleep(1); // tiempo de "pensar" entre acciones, como un usuario real
}
