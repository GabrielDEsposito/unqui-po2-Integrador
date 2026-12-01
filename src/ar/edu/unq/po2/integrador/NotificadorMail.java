package ar.edu.unq.po2.integrador;


public class NotificadorMail implements ObservadorReserva{
	//private static final Set<TipoEstado> estadosQueNotifican = EnumSet.of(TipoEstado.CONFIRMADA, TipoEstado.EN_CURSO, TipoEstado.FINALIZADA);
	private final MailSender mailSender;

	public NotificadorMail(MailSender mailSender) {
		this.mailSender = mailSender;
	}
	
	@Override
	public void reservaConfirmada(Reserva reserva) {
		this.enviar(reserva, TipoEstado.CONFIRMADA);
	}

	@Override
	public void reservaEnCurso(Reserva reserva) {
		this.enviar(reserva, TipoEstado.EN_CURSO);
	}

	@Override
	public void reservaFinalizada(Reserva reserva) {
		this.enviar(reserva, TipoEstado.FINALIZADA);
	}
	
	private void enviar(Reserva reserva, TipoEstado estado) {
		mailSender.enviarMail(reserva.getCliente().getEmail(),"Tu reserva cambió de estado", "El nuevo estado de tu reserva es: " + estado, null);
	}
}