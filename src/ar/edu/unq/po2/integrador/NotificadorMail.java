package ar.edu.unq.po2.integrador;


public class NotificadorMail implements ObservadorReserva{
	private final MailSender mailSender;

	public NotificadorMail(MailSender mailSender) {
		this.mailSender = mailSender;
	}

	@Override
	public void actualizarEstado(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo) {
		if (nuevo.requiereNotificacionEmail()) {
			mailSender.enviarMail(reserva.getCliente().getEmail(),
				"Tu reserva cambió de estado",
				"El nuevo estado de tu reserva es: " + nuevo.tipo(),
				null);
		}
	}
}