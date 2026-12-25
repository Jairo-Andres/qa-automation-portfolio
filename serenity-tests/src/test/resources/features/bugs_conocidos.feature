# language: es
@known-bug
Característica: Bugs conocidos del hotel
  Describen el comportamiento esperado, así que fallan mientras el bug exista (ver docs/BUGS.md).

  @severity=critical @TC-SER-05
  Escenario: TC-SER-05 · Los mensajes de los huéspedes solo se leen con sesión iniciada (BUG-17)
    Cuando Ana pide la lista de mensajes sin iniciar sesión
    Entonces el hotel le deniega el acceso

  @severity=critical @TC-SER-06
  Escenario: TC-SER-06 · La web avisa si las fechas elegidas están ocupadas (BUG-18)
    Dado que Luis, de recepción, ha creado una habitación "Double" de 150 libras
    Y Ana la ha reservado del "2027-03-10" al "2027-03-12"
    Cuando Marta intenta reservarla en la web del "2027-03-11" al "2027-03-13"
    Entonces la web le avisa de que no puede reservar

  @severity=normal @TC-SER-07
  Escenario: TC-SER-07 · No se aceptan reservas en fechas pasadas (BUG-19)
    Dado que Luis, de recepción, ha creado una habitación "Double" de 150 libras
    Cuando Ana intenta reservarla del "2020-01-01" al "2020-01-03"
    Entonces su reserva se rechaza por datos no válidos

  @severity=normal @TC-SER-08
  Escenario: TC-SER-08 · El total nunca es negativo (BUG-20)
    Dado que Luis, de recepción, ha creado una habitación "Double" de 150 libras
    Cuando Ana abre esa habitación del "2027-03-12" al "2027-03-10"
    Entonces el total no es negativo
