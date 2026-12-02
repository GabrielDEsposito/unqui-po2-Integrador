package ar.edu.unq.po2.test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.Cliente;
import ar.edu.unq.po2.integrador.EstadoCancelada;
import ar.edu.unq.po2.integrador.EstadoCheckIn;
import ar.edu.unq.po2.integrador.EstadoConfirmada;
import ar.edu.unq.po2.integrador.EstadoEnCurso;
import ar.edu.unq.po2.integrador.EstadoFinalizada;
import ar.edu.unq.po2.integrador.EstadoReserva;
import ar.edu.unq.po2.integrador.EstadoSolicitudPendiente;
import ar.edu.unq.po2.integrador.MailSender;
import ar.edu.unq.po2.integrador.NotificadorMail;
import ar.edu.unq.po2.integrador.Reserva;

public class NotificadorMailTest {

	private MailSender mail;
	private Reserva reserva;
	private NotificadorMail notificador;
	private EstadoReserva anterior;

	@BeforeEach
	void setUp() {
		mail = mock(MailSender.class);
		reserva = mock(Reserva.class);
		when(reserva.getCliente()).thenReturn(new Cliente("Ana", "ana@mail.com"));
		notificador = new NotificadorMail(mail);
		anterior = new EstadoSolicitudPendiente();
	}
	
	@Test
	void enviaMailAlConfirmarConElNombreDelEstado() {
		notificador.actualizarEstado(reserva, anterior, new EstadoConfirmada());

		verify(mail).enviarMail(eq("ana@mail.com"), anyString(), contains("CONFIRMADA"), isNull());
	}
	
	@Test
	void enviaMailEnConfirmadaEnCursoYFinalizada() {
		notificador.actualizarEstado(reserva, anterior, new EstadoConfirmada());
		notificador.actualizarEstado(reserva, anterior, new EstadoEnCurso());
		notificador.actualizarEstado(reserva, anterior, new EstadoFinalizada());

		verify(mail, times(3)).enviarMail(eq("ana@mail.com"), anyString(), anyString(), isNull());
	}

	@Test
	void noEnviaMailAlCancelar() {
		notificador.actualizarEstado(reserva, anterior, new EstadoSolicitudPendiente());
		notificador.actualizarEstado(reserva, anterior, new EstadoCheckIn());
		notificador.actualizarEstado(reserva, anterior, new EstadoCancelada());

		verifyNoInteractions(mail);
	}
}