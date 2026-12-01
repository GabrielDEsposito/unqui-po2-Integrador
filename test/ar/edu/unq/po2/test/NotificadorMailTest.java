package ar.edu.unq.po2.test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.Cliente;
import ar.edu.unq.po2.integrador.MailSender;
import ar.edu.unq.po2.integrador.NotificadorMail;
import ar.edu.unq.po2.integrador.Reserva;

public class NotificadorMailTest {

	@Test
	void enviaMailEnConfirmadaEnCursoYFinalizada() {
		MailSender mail = mock(MailSender.class);
		Reserva reserva = mock(Reserva.class);
		when(reserva.getCliente()).thenReturn(new Cliente("Ana", "ana@mail.com"));
		NotificadorMail notificador = new NotificadorMail(mail);

		notificador.reservaConfirmada(reserva);
		notificador.reservaEnCurso(reserva);
		notificador.reservaFinalizada(reserva);

		verify(mail, times(3)).enviarMail(eq("ana@mail.com"), anyString(), anyString(), any());
	}

	@Test
	void noEnviaMailAlCancelar() {
		MailSender mail = mock(MailSender.class);
		Reserva reserva = mock(Reserva.class);
		NotificadorMail n = new NotificadorMail(mail);

		n.reservaCancelada(reserva);

		verifyNoInteractions(mail);
	}
}