# language: es
Característica: Habitaciones y reservas

  @severity=critical @TC-SER-03
  Escenario: TC-SER-03 · Una habitación nueva se puede consultar en la web con su precio
    Dado que Luis, de recepción, ha creado una habitación "Suite" de 321 libras
    Cuando Ana abre la página de esa habitación
    Entonces ve una "Suite" a 321 libras por noche

  @smoke @severity=blocker @TC-SER-04
  Escenario: TC-SER-04 · Una habitación no se puede reservar dos veces en las mismas fechas
    Dado que Luis, de recepción, ha creado una habitación "Double" de 150 libras
    Y Ana la ha reservado del "2027-03-10" al "2027-03-12"
    Cuando Marta intenta reservarla del "2027-03-11" al "2027-03-13"
    Entonces su reserva se rechaza por conflicto de fechas
