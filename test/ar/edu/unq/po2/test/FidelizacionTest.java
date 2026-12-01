package ar.edu.unq.po2.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.Fidelizacion;
import ar.edu.unq.po2.integrador.Reserva;

public class FidelizacionTest {

	private final PrintStream original = System.out;
	private ByteArrayOutputStream salida;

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
		new Fidelizacion().reservaCancelada(mock(Reserva.class));

		assertTrue(salida.toString().contains("5%"));
	}

	@Test
	void conCualquierOtroEventoNoEnviaNada() {
		Fidelizacion fidelizacion = new Fidelizacion();
		Reserva reserva = mock(Reserva.class);

		fidelizacion.reservaConfirmada(reserva);
		fidelizacion.reservaEnCurso(reserva);
		fidelizacion.reservaFinalizada(reserva);

		assertEquals("", salida.toString());
	}
}