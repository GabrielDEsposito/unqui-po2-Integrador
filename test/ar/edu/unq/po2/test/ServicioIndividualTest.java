package ar.edu.unq.po2.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.Categoria;
import ar.edu.unq.po2.integrador.Cupo;
import ar.edu.unq.po2.integrador.ServicioIndividual;
import ar.edu.unq.po2.integrador.AtributoBooleano;
import ar.edu.unq.po2.integrador.AtributoNumerico;
import ar.edu.unq.po2.integrador.AtributoTexto;

public class ServicioIndividualTest {

	private ServicioIndividual hotel() {
		return new ServicioIndividual(1, "Hotel Central", "Centro", "OperadorX",
				Categoria.ALOJAMIENTO, 15000, 0, new Cupo(5, null, null));
	}
	
	@Test
	void servicioSinAtributosEsValido() {
		assertTrue(hotel().esValido());
	}
	
	@Test
	void servicioConNombreEnBlancoEsInvalido() {
		ServicioIndividual s = new ServicioIndividual(1, "  ", "d", "Op",
				Categoria.ALOJAMIENTO, 1000, 0, new Cupo(5, null, null));
		assertFalse(s.esValido());
	}

	@Test
	void servicioConAtributoObligatorioSinValorEsInvalido() {
		ServicioIndividual hotel = hotel();
		hotel.agregarAtributo(new AtributoNumerico("CapacidadMaxima", true));
		assertFalse(hotel.esValido());
	}

	@Test
	void servicioConAtributosCorrectosEsValido() {
		ServicioIndividual hotel = hotel();
		hotel.agregarAtributo(new AtributoNumerico("CapacidadMaxima", true, 40.0));
		hotel.agregarAtributo(new AtributoBooleano("PoliticaMascotas", false));
		assertTrue(hotel.esValido());
	}

	@Test
	void servicioSeVuelveValidoAlAsignarElValorAlAtributo() {
		ServicioIndividual hotel = hotel();
		AtributoNumerico capacidad = new AtributoNumerico("CapacidadMaxima", true);
		hotel.agregarAtributo(capacidad);
		assertFalse(hotel.esValido());

		capacidad.asignar(40.0);
		assertTrue(hotel.esValido());
	}

	@Test
	void noSePuedeAgregarUnAtributoDuplicado() {
		ServicioIndividual hotel = hotel();
		hotel.agregarAtributo(new AtributoTexto("email", true, "a@b.com"));
		assertThrows(IllegalArgumentException.class,
				() -> hotel.agregarAtributo(new AtributoTexto("email", false)));
	}
	
	@Test
	void servicioIndividualRespondeConSusDatos() {
		ServicioIndividual hotel = new ServicioIndividual(1, "Hotel Central", "Centro", "OperadorX",
				Categoria.ALOJAMIENTO, 15000, 10, new Cupo(5, null, null));

		assertTrue(hotel.perteneceACategoria(Categoria.ALOJAMIENTO));
		assertFalse(hotel.perteneceACategoria(Categoria.VUELO));
		assertTrue(hotel.tieneCupoDisponible());
		assertEquals(13500.0, hotel.getPrecioFinal(), 0.001);
	}

	@Test
	void descuentoFueraDeRangoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> new ServicioIndividual(1, "Hotel", "desc", "Op",
				Categoria.ALOJAMIENTO, 1000, 101, new Cupo(5, null, null)));
		assertThrows(IllegalArgumentException.class, () -> new ServicioIndividual(1, "Hotel", "desc", "Op",
				Categoria.ALOJAMIENTO, 1000, -1, new Cupo(5, null, null)));
	}

	@Test
	void getters() {
		Cupo cupo = new Cupo(5, null, null);
		ServicioIndividual s = new ServicioIndividual(7, "Hotel", "desc", "OperadorX",
				Categoria.ALOJAMIENTO, 1000, 0, cupo);

		assertEquals(7, s.getReservaId());
		assertEquals("OperadorX", s.getProveedor());
		assertEquals(Categoria.ALOJAMIENTO, s.getCategoria());
		assertSame(cupo, s.getCupo());
		assertEquals(1000.0, s.getPrecioBase(), 0.001);
		assertEquals(1000.0, s.getPrecioFinal(), 0.001);
	}

	@Test
	void sinCupoNoHayDisponibilidad() {
		ServicioIndividual s = new ServicioIndividual(1, "Hotel", "desc", "Op",
				Categoria.ALOJAMIENTO, 1000, 0, new Cupo(0, null, null));
		assertFalse(s.tieneCupoDisponible());
	}

	@Test
	void descuentosEnLosLimitesSonValidos() {
		ServicioIndividual gratis = new ServicioIndividual(1, "H", "d", "Op",
				Categoria.ALOJAMIENTO, 1000, 100, new Cupo(1, null, null));
		ServicioIndividual sinDescuento = new ServicioIndividual(2, "H", "d", "Op",
				Categoria.ALOJAMIENTO, 1000, 0, new Cupo(1, null, null));

		assertEquals(0.0, gratis.getPrecioFinal(), 0.001);
		assertEquals(1000.0, sinDescuento.getPrecioFinal(), 0.001);
	}
}