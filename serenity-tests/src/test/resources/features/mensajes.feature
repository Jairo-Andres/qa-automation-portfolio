# language: es
Característica: Mensajes de los huéspedes
  El formulario de contacto es la vía para preguntar antes de reservar:
  lo que escribe el huésped tiene que llegar a recepción.

  @smoke @severity=critical @TC-SER-01
  Escenario: TC-SER-01 · Un mensaje enviado desde la web llega a recepción
    Dado que Ana visita la web del hotel
    Cuando envía un mensaje de contacto
    Entonces la web le confirma que se ha enviado
    Y Luis, de recepción, lo encuentra en su panel

  @severity=normal @TC-SER-02
  Escenario: TC-SER-02 · Un asunto demasiado corto se rechaza con un aviso
    Dado que Ana visita la web del hotel
    Cuando envía un mensaje con el asunto "Hola"
    Entonces la web le avisa de que "Subject must be between 5 and 100 characters."
