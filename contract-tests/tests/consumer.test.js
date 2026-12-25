// Consumidor: prueba el cliente contra un servidor simulado y genera el contrato en pacts/.
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { MatchersV3, PactV4 } from '@pact-foundation/pact';
import { BookingClient } from '../src/bookingClient.js';

const { boolean, fromProviderState, integer, like, regex, string } = MatchersV3;

const pact = new PactV4({ consumer: 'web-hotel', provider: 'restful-booker', dir: 'pacts', logLevel: 'error' });
const date = (value) => regex(/^\d{4}-\d{2}-\d{2}$/, value);

const BOOKING = {
  firstname: 'Ana',
  lastname: 'García',
  totalprice: 150,
  depositpaid: true,
  bookingdates: { checkin: '2027-03-01', checkout: '2027-03-04' },
};
// Solo los campos y tipos que usa el cliente: si la API añade otros, el contrato sigue siendo válido
const BOOKING_SHAPE = {
  firstname: string(BOOKING.firstname),
  lastname: string(BOOKING.lastname),
  totalprice: integer(BOOKING.totalprice),
  depositpaid: boolean(BOOKING.depositpaid),
  bookingdates: { checkin: date('2027-03-01'), checkout: date('2027-03-04') },
};

test('TC-CON-01 · Iniciar sesión devuelve un token', () =>
  pact.addInteraction()
    .uponReceiving('un inicio de sesión correcto')
    .withRequest('POST', '/auth', (r) => r.jsonBody({ username: 'admin', password: 'password123' }))
    .willRespondWith(200, (r) => r.jsonBody({ token: string('abc123') }))
    .executeTest(async ({ url }) => {
      assert.equal(await new BookingClient(url).signIn('admin', 'password123'), 'abc123');
    }));

test('TC-CON-02 · Unas credenciales incorrectas no dan token', () =>
  pact.addInteraction()
    .uponReceiving('un inicio de sesión incorrecto')
    .withRequest('POST', '/auth', (r) => r.jsonBody({ username: 'admin', password: 'otra' }))
    .willRespondWith(200, (r) => r.jsonBody({ reason: like('Bad credentials') }))
    .executeTest(async ({ url }) => {
      await assert.rejects(new BookingClient(url).signIn('admin', 'otra'), /Credenciales incorrectas/);
    }));

test('TC-CON-03 · Crear una reserva devuelve su identificador', () =>
  pact.addInteraction()
    .uponReceiving('el alta de una reserva')
    .withRequest('POST', '/booking', (r) => r.headers({ Accept: 'application/json' }).jsonBody(BOOKING))
    .willRespondWith(200, (r) => r.jsonBody({ bookingid: integer(7), booking: BOOKING_SHAPE }))
    .executeTest(async ({ url }) => {
      const created = await new BookingClient(url).create(BOOKING);
      assert.equal(created.bookingid, 7);
      assert.deepEqual(created.booking, BOOKING);
    }));

test('TC-CON-04 · Consultar una reserva devuelve sus datos', () =>
  pact.addInteraction()
    .given('existe una reserva')
    .uponReceiving('la consulta de una reserva')
    .withRequest('GET', fromProviderState('/booking/${id}', '/booking/7'), (r) => r.headers({ Accept: 'application/json' }))
    .willRespondWith(200, (r) => r.jsonBody(BOOKING_SHAPE))
    .executeTest(async ({ url }) => {
      assert.deepEqual(await new BookingClient(url).find(7), BOOKING);
    }));

test('TC-CON-05 · Consultar una reserva que no existe devuelve 404', () =>
  pact.addInteraction()
    .given('no existe la reserva 999999')
    .uponReceiving('la consulta de una reserva inexistente')
    .withRequest('GET', '/booking/999999', (r) => r.headers({ Accept: 'application/json' }))
    .willRespondWith(404)
    .executeTest(async ({ url }) => {
      assert.equal(await new BookingClient(url).find(999999), null);
    }));

test('TC-CON-06 · Cancelar una reserva exige el token', () =>
  pact.addInteraction()
    .given('existe una reserva y hay sesión')
    .uponReceiving('la cancelación de una reserva')
    .withRequest('DELETE', fromProviderState('/booking/${id}', '/booking/7'),
      (r) => r.headers({ Cookie: fromProviderState('token=${token}', 'token=abc123') }))
    .willRespondWith(201)   // lo correcto sería 200 o 204 (BUG-02); el contrato recoge lo que hay
    .executeTest(async ({ url }) => {
      await new BookingClient(url).cancel(7, 'abc123');
    }));

test('TC-CON-07 · Sin sesión no se puede cancelar', () =>
  pact.addInteraction()
    .given('existe una reserva')
    .uponReceiving('una cancelación sin sesión')
    .withRequest('DELETE', fromProviderState('/booking/${id}', '/booking/7'))
    .willRespondWith(403)
    .executeTest(async ({ url }) => {
      await assert.rejects(new BookingClient(url).cancel(7), /403/);
    }));
