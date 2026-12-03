package ar.edu.unq.po2.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.*;

public class ReservaTest {

	private Cliente cliente;
	private Reserva reserva;
	private ItemCatalogo excursionGuiadaMuseo;
	private EstadoTraslado trasladoExpress;
	private ObservadorReserva observadorMail;
	private ObservadorReserva observadorPush;

	@BeforeEach
	void setUp() {
		cliente = new Cliente("Juan", "juan123@gmail.com");
		reserva = new Reserva(cliente);

		excursionGuiadaMuseo = mock(ItemCatalogo.class);
		when(excursionGuiadaMuseo.tieneCupoDisponible()).thenReturn(true);
		when(excursionGuiadaMuseo.getPrecioFinal()).thenReturn(5000.0);
		when(excursionGuiadaMuseo.getNombre()).thenReturn("Excursión Museo");

		trasladoExpress = mock(EstadoTraslado.class);
		when(trasladoExpress.calcularCostoTraslado(reserva)).thenReturn(5000.0);

		observadorMail = mock(ObservadorReserva.class);
		observadorPush = mock(ObservadorReserva.class);
	}

	// ---------- datos básicos ----------
	@Test
	void arrancaPendienteYSinVouchers() {
		assertEquals(TipoEstado.SOLICITUD_PENDIENTE, reserva.getEstadoActual().tipo());
		assertTrue(reserva.getVouchers().isEmpty());
	}

	@Test
	void getClienteDevuelveElClienteDeLaReserva() {
		assertSame(cliente, reserva.getCliente());
	}

	@Test
	void setMetodoPagoGuardaElMetodoDePago() {
		MetodoPago metodo = mock(MetodoPago.class);
		reserva.setMetodoPago(metodo);
		assertSame(metodo, reserva.getMetodoPago());
	}

	@Test
	void guardaLaEstrategiaDeTraslado() {
		reserva.setEstrategiaDeTraslado(trasladoExpress);
		assertSame(trasladoExpress, reserva.getEstrategiaDeTraslado());
	}

	@Test
	void getItemsNoPermiteModificarLaLista() {
		assertThrows(UnsupportedOperationException.class, () -> reserva.getItems().add(excursionGuiadaMuseo));
	}

	// ---------- servicios ----------
	@Test
	void testAgregarServicio() {
		reserva.agregarServicio(excursionGuiadaMuseo);
		assertEquals(excursionGuiadaMuseo, reserva.getItems().get(0));
	}

	@Test
	void testQuitarServicio() {
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.quitarServicio(excursionGuiadaMuseo);
		assertEquals(0, reserva.getItems().size());
	}

	@Test
	void noSePuedenAgregarNiQuitarServiciosDespuesDeConfirmar() {
		reserva.confirmar();
		assertThrows(OperacionInvalidaException.class, () -> reserva.agregarServicio(excursionGuiadaMuseo));
		assertThrows(OperacionInvalidaException.class, () -> reserva.quitarServicio(excursionGuiadaMuseo));
	}

	@Test
	void costoServicioSumaLosPreciosFinales() {
		ItemCatalogo otro = mock(ItemCatalogo.class);
		when(otro.getPrecioFinal()).thenReturn(2500.0);
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.agregarServicio(otro);

		assertEquals(7500.0, reserva.costoServicio(), 0.001);
	}
	
	// ---------- cupos ----------
	@Test
	void testElClienteConfirmaReservaYSeRestaCupo() {
		reserva.agregarServicio(excursionGuiadaMuseo);

		reserva.confirmar();

		verify(excursionGuiadaMuseo).reservarCupo(1);
		assertEquals(TipoEstado.CONFIRMADA, reserva.getEstadoActual().tipo());
	}

	@Test
	void reservarCuposSinCupoLanzaExcepcionConElNombreYNoCambiaDeEstado() {
		when(excursionGuiadaMuseo.tieneCupoDisponible()).thenReturn(false);
		reserva.agregarServicio(excursionGuiadaMuseo);

		CupoInsuficienteException e = assertThrows(CupoInsuficienteException.class, reserva::confirmar);

		assertTrue(e.getMessage().contains("Excursión Museo"));
		verify(excursionGuiadaMuseo, never()).reservarCupo(anyInt());
		assertEquals(TipoEstado.SOLICITUD_PENDIENTE, reserva.getEstadoActual().tipo());
	}

	// ---------- cancelaciones ----------
	@Test
	void cancelarDesdePendienteNoTocaLosCupos() {
		reserva.agregarServicio(excursionGuiadaMuseo);

		reserva.cancelar();

		verify(excursionGuiadaMuseo, never()).liberarCupo(anyInt());
		assertEquals(TipoEstado.CANCELADA, reserva.getEstadoActual().tipo());
	}

	@Test
	void cancelarDesdeConfirmadaLiberaElCupo() {
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.confirmar();

		reserva.cancelar();

		verify(excursionGuiadaMuseo).liberarCupo(1);
		assertEquals(TipoEstado.CANCELADA, reserva.getEstadoActual().tipo());
	}

	@Test
	void clienteCancelaEnCheckInYSeLiberaCupoYSeReembolsaServiciosMasTraslado() {
		reserva.setEstrategiaDeTraslado(trasladoExpress);
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.confirmar();
		reserva.hacerCheckIn();

		reserva.cancelar();

		verify(excursionGuiadaMuseo).liberarCupo(1);
		assertEquals(1, reserva.getVouchers().size());
		assertEquals(10000.0, reserva.getVouchers().get(0).getMonto(), 0.01);
		assertEquals(TipoEstado.CANCELADA, reserva.getEstadoActual().tipo());
	}

	@Test
	void cancelarEnCheckInSinTrasladoReembolsaSoloLosServicios() {
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.confirmar();
		reserva.hacerCheckIn();

		reserva.cancelar();

		assertEquals(5000.0, reserva.getVouchers().get(0).getMonto(), 0.01);
	}

	@Test
	void cancelarEnCursoReembolsaSoloServiciosYNoLiberaCupo() {
		reserva.setEstrategiaDeTraslado(trasladoExpress);
		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.confirmar();
		reserva.hacerCheckIn();
		reserva.iniciar();

		reserva.cancelar();

		assertEquals(5000.0, reserva.getVouchers().get(0).getMonto(), 0.01);
		verify(excursionGuiadaMuseo, never()).liberarCupo(anyInt());
	}

	@Test
	void testReembolsarServiciosGeneraVoucherSoloConElCostoDeLosServicios() {
		reserva.agregarServicio(excursionGuiadaMuseo);

		reserva.reembolsarServicios();

		assertEquals(1, reserva.getVouchers().size());
		assertEquals(5000.0, reserva.getVouchers().get(0).getMonto(), 0.01);
	}

	@Test
	void registrarVoucherLoAgregaALosVouchersDeLaReserva() {
		Voucher voucher = mock(Voucher.class);

		reserva.registrarVoucher(voucher);

		assertEquals(1, reserva.getVouchers().size());
		assertSame(voucher, reserva.getVouchers().get(0));
	}

	// ---------- flujo completo ----------
	@Test
	void flujoCompletoHastaFinalizada() {
		reserva.confirmar();
		reserva.hacerCheckIn();
		reserva.iniciar();
		reserva.finalizar();

		assertEquals(TipoEstado.FINALIZADA, reserva.getEstadoActual().tipo());
		assertThrows(OperacionInvalidaException.class, reserva::cancelar);
	}

	@Test
	void noSePuedeSaltearEstados() {
		assertThrows(OperacionInvalidaException.class, reserva::hacerCheckIn);
		assertThrows(OperacionInvalidaException.class, reserva::iniciar);
		assertThrows(OperacionInvalidaException.class, reserva::finalizar);
	}

	// ---------- delegación en el estado ----------
	@Test
	void lasOperacionesSeDelegaEnElEstadoActual() {
		EstadoReserva estado = mock(EstadoReserva.class);
		reserva.setEstadoActual(estado);

		reserva.agregarServicio(excursionGuiadaMuseo);
		reserva.quitarServicio(excursionGuiadaMuseo);
		reserva.confirmar();
		reserva.hacerCheckIn();
		reserva.iniciar();
		reserva.finalizar();
		reserva.cancelar();

		verify(estado).agregarServicio(reserva, excursionGuiadaMuseo);
		verify(estado).quitarServicio(reserva, excursionGuiadaMuseo);
		verify(estado).confirmar(reserva);
		verify(estado).hacerCheckIn(reserva);
		verify(estado).iniciar(reserva);
		verify(estado).finalizar(reserva);
		verify(estado).cancelar(reserva);
	}

	// ---------- observers ----------
	@Test
	void unObservadorEsNotificadoConElEstadoAnteriorYElNuevo() {
		EstadoReserva anterior = reserva.getEstadoActual();
		EstadoReserva nuevo = mock(EstadoReserva.class);
		reserva.agregarObservador(observadorMail);

		reserva.setEstadoActual(nuevo);

		verify(observadorMail).actualizarEstado(reserva, anterior, nuevo);
	}

	@Test
	void todosLosObservadoresSonNotificadosCuandoCambiaElEstado() {
		EstadoReserva anterior = reserva.getEstadoActual();
		EstadoReserva nuevo = mock(EstadoReserva.class);
		reserva.agregarObservador(observadorMail);
		reserva.agregarObservador(observadorPush);

		reserva.setEstadoActual(nuevo);

		verify(observadorMail).actualizarEstado(reserva, anterior, nuevo);
		verify(observadorPush).actualizarEstado(reserva, anterior, nuevo);
	}

	@Test
	void unaTransicionRealNotificaAnteriorYNuevo() {
		EstadoReserva anterior = reserva.getEstadoActual();
		reserva.agregarObservador(observadorMail);

		reserva.confirmar();

		verify(observadorMail).actualizarEstado(eq(reserva), eq(anterior), any(EstadoConfirmada.class));
	}

	@Test
	void unObservadorQuitadoYaNoEsNotificado() {
		reserva.agregarObservador(observadorMail);
		reserva.quitarObservador(observadorMail);

		reserva.setEstadoActual(mock(EstadoReserva.class));

		verifyNoInteractions(observadorMail);
	}

	// ---------- visitor y fechas ----------
	@Test
	void aceptarLeDiceAlVisitorQueVisiteLaReserva() {
		ReporteVisitor visitor = mock(ReporteVisitor.class);

		reserva.aceptar(visitor);

		verify(visitor).visitarReserva(reserva);
	}

	@Test
	void setFechaGuardaLaFecha() {
		reserva.setFecha(LocalDate.of(2026, 6, 15));
	    assertEquals(LocalDate.of(2026, 6, 15), reserva.getFecha());
	}

	@Test
	void sinFechaNoEstaEnPeriodo() {
		assertFalse(reserva.estaEnPeriodo(new Cupo(0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))));
	}

	@Test
	void conFechaEstaEnPeriodoSoloDentroDeLosLimites() {
		reserva.setFecha(LocalDate.of(2026, 6, 15));

		assertTrue(reserva.estaEnPeriodo(new Cupo(0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))));
		assertTrue(reserva.estaEnPeriodo(new Cupo(0, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 15))));
		assertFalse(reserva.estaEnPeriodo(new Cupo(0, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 12, 31))));
		assertFalse(reserva.estaEnPeriodo(new Cupo(0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 1))));
	}
}