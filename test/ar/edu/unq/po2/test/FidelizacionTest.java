package ar.edu.unq.po2.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.EstadoCheckIn;
import ar.edu.unq.po2.integrador.Fidelizacion;
import ar.edu.unq.po2.integrador.Reserva;

public class FidelizacionTest {

	private final PrintStream original = System.out;
	private ByteArrayOutputStream salida;
	private final EstadoReserva anterior = new EstadoCheckIn();

	@BeforeEach
	void capturarSalida() {
		salida = new ByteArrayOutputStream();
		System.setOut(new PrintStream(salida));
	}

	@AfterEach
	void restaurarSalida() {
		System.setOut(original);
	}

	@Test
	void alCancelarEnviaElCuponDel5Porciento() {
		new Fidelizacion().actualizarEstado(mock(Reserva.class), anterior, new EstadoCancelada());

		assertTrue(salida.toString().contains("5%"));
	}

	@Test
	void conCualquierOtroEventoNoEnviaNada() {
		Fidelizacion fidelizacion = new Fidelizacion();
		Reserva reserva = mock(Reserva.class);

		fidelizacion.actualizarEstado(reserva, anterior, new EstadoSolicitudPendiente());
		fidelizacion.actualizarEstado(reserva, anterior, new EstadoConfirmada());
		fidelizacion.actualizarEstado(reserva, anterior, new EstadoCheckIn());
		fidelizacion.actualizarEstado(reserva, anterior, new EstadoEnCurso());
		fidelizacion.actualizarEstado(reserva, anterior, new EstadoFinalizada());

		assertEquals("", salida.toString());
	}
}