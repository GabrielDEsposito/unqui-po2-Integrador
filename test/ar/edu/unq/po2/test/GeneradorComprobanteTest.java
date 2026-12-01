package ar.edu.unq.po2.test;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.GeneradorComprobante;
import ar.edu.unq.po2.integrador.Reserva;
import ar.edu.unq.po2.integrador.Voucher;

public class GeneradorComprobanteTest {

	@Test
	void alFinalizarRegistraUnVoucherConElCostoDeLaReserva() {
		Reserva reserva = mock(Reserva.class);
		when(reserva.costoServicio()).thenReturn(10000.0);

		new GeneradorComprobante().reservaFinalizada(reserva);

		verify(reserva).costoServicio();
		verify(reserva).registrarVoucher(any(Voucher.class));
	}

	@Test
	void conOtrosEventosNoHaceNada() {
		Reserva reserva = mock(Reserva.class);
		GeneradorComprobante generador = new GeneradorComprobante();

		generador.reservaConfirmada(reserva);
		generador.reservaEnCurso(reserva);
		generador.reservaCancelada(reserva);

		verifyNoInteractions(reserva);
	}
}