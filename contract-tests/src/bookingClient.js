/** Cliente de la API de reservas, como el que tendría la web de un hotel. Es el "consumidor" del contrato. */
export class BookingClient {
  constructor(baseUrl) {
    this.baseUrl = baseUrl;
  }

  async signIn(username, password) {
    const { token } = await this.#send('POST', '/auth', { body: { username, password } });
    if (!token) throw new Error('Credenciales incorrectas');   // la API responde 200 también cuando fallan (BUG-03)
    return token;
  }

  create(booking) {
    return this.#send('POST', '/booking', { body: booking });
  }

  /** Devuelve la reserva, o null si no existe. */
  async find(id) {
    return this.#send('GET', `/booking/${id}`, { missing: null });
  }

  async cancel(id, token) {
    await this.#send('DELETE', `/booking/${id}`, { token });
  }

  async #send(method, path, { body, token, missing } = {}) {
    const response = await fetch(this.baseUrl + path, {
      method,
      headers: {
        Accept: 'application/json',
        ...(body && { 'Content-Type': 'application/json' }),
        ...(token && { Cookie: `token=${token}` }),
      },
      body: body && JSON.stringify(body),
    });
    if (response.status === 404 && missing !== undefined) return missing;
    if (!response.ok) throw new Error(`${method} ${path} → ${response.status}`);
    return response.headers.get('content-type')?.includes('json') ? response.json() : undefined;
  }
}
