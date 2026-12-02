package ar.edu.unq.po2.test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.GeneradorComprobante;
import ar.edu.unq.po2.integrador.Reserva;
import ar.edu.unq.po2.integrador.Voucher;

public class GeneradorComprobanteTest {

	private final EstadoReserva anterior = new EstadoEnCurso();
	
	@Test
	void alFinalizarRegistraUnVoucherConElCostoDeLaReserva() {
		Reserva reserva = mock(Reserva.class);
		when(reserva.costoServicio()).thenReturn(10000.0);

		new GeneradorComprobante().actualizarEstado(reserva, anterior, new EstadoFinalizada());

		verify(reserva).costoServicio();
		verify(reserva).registrarVoucher(any(Voucher.class));
	}

	@Test
	void conOtrosEstadosNoHaceNada() {
		Reserva reserva = mock(Reserva.class);
		GeneradorComprobante generador = new GeneradorComprobante();

		generador.actualizarEstado(reserva, anterior, new EstadoSolicitudPendiente());
		generador.actualizarEstado(reserva, anterior, new EstadoConfirmada());
		generador.actualizarEstado(reserva, anterior, new EstadoCheckIn());
		generador.actualizarEstado(reserva, anterior, new EstadoEnCurso());
		generador.actualizarEstado(reserva, anterior, new EstadoCancelada());

		verifyNoInteractions(reserva);
	}
}