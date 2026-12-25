// Proveedor: repite las peticiones del contrato contra la API real y compara las respuestas.
import { test } from 'node:test';
import { Verifier } from '@pact-foundation/pact';
import { BookingClient } from '../src/bookingClient.js';

const API_URL = process.env.API_URL ?? 'http://localhost:3001';
const client = new BookingClient(API_URL);

// Prepara en la API los datos que necesita cada interacción
const createBooking = async () => {
  const { bookingid } = await client.create({
    firstname: 'Marta',
    lastname: 'Ruiz',
    totalprice: 90,
    depositpaid: false,
    bookingdates: { checkin: '2027-05-01', checkout: '2027-05-02' },
  });
  return { id: bookingid };
};

test(`La API cumple el contrato de web-hotel`, () =>
  new Verifier({
    providerBaseUrl: API_URL,
    provider: 'restful-booker',
    pactUrls: ['pacts/web-hotel-restful-booker.json'],
    logLevel: 'error',
    stateHandlers: {
      'existe una reserva': createBooking,
      'existe una reserva y hay sesión': async () => ({
        ...(await createBooking()),
        token: await client.signIn('admin', 'password123'),
      }),
      'no existe la reserva 999999': async () => {},
    },
  }).verifyProvider());
