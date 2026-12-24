# language: es
@known-bug
Característica: Bugs conocidos del hotel
  Describen el comportamiento esperado, así que fallan mientras el bug exista (ver docs/BUGS.md).

  @severity=critical @TC-SER-05
  Escenario: TC-SER-05 · Los mensajes de los huéspedes solo se leen con sesión iniciada (BUG-17)
    Cuando Ana pide la lista de mensajes sin iniciar sesión
    Entonces el hotel le deniega el acceso
