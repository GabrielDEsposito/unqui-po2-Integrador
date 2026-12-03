package ar.edu.unq.po2.test;

import ar.edu.unq.po2.integrador.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AtributoDinamicoTest {

    private ServicioIndividual hotel;

    @BeforeEach
    void setUp() {
        Cupo cupo = mock(Cupo.class);
        hotel = new ServicioIndividual(1, "Noche de Hotel Central", "Hotel 4 estrellas",
                "Hoteles SA", Categoria.ALOJAMIENTO, 15000, 0, cupo);
    }

    @Test
    void guardaNombreYObligatoriedad() {
        AtributoTexto a = new AtributoTexto("email", true);
        assertEquals("email", a.getNombre());
        assertTrue(a.esObligatorio());
        assertFalse(new AtributoTexto("apodo", false).esObligatorio());
    }
    
 // ---------- Tests de AtributoTexto ----------

    @Test
    void textoObligatorioSinValorOEnBlancoEsInvalido() {
        assertFalse(new AtributoTexto("email", true).esValido());
        assertFalse(new AtributoTexto("email", true, "   ").esValido());
    }

    @Test
    void textoObligatorioConValorEsValido() {
        AtributoTexto a = new AtributoTexto("email", true, "a@b.com");
        assertTrue(a.esValido());
        assertEquals("a@b.com", a.getValor());
    }

    @Test
    void textoOpcionalSinValorEsValido() {
        assertTrue(new AtributoTexto("apodo", false).esValido());
    }

    @Test
    void textoAsignarPosteriorLoHaceValido() {
        AtributoTexto a = new AtributoTexto("email", true);
        a.asignar("x@y.com");
        assertTrue(a.esValido());
        assertEquals("x@y.com", a.getValor());
    }

    // ---------- Tests de AtributoNumérico ----------

    @Test
    void numericoObligatorioSinValorEsInvalido() {
        assertFalse(new AtributoNumerico("CapacidadMaxima", true).esValido());
    }

    @Test
    void numericoObligatorioConValorEsValido() {
        AtributoNumerico a = new AtributoNumerico("CapacidadMaxima", true, 40.0);
        assertTrue(a.esValido());
        assertEquals(40.0, a.getValor());
    }

    @Test
    void numericoAsignarPosteriorLoHaceValido() {
        AtributoNumerico a = new AtributoNumerico("CapacidadMaxima", true);
        a.asignar(10.0);
        assertTrue(a.esValido());
        assertEquals(10.0, a.getValor());
    }

    @Test
    void numericoOpcionalSinValorEsValido() {
        assertTrue(new AtributoNumerico("RatingEstrellas", false).esValido());
    }

    // ---------- Tests de AtributoBooleano ----------

    @Test
    void booleanoObligatorioSinValorEsInvalido() {
        assertFalse(new AtributoBooleano("PoliticaMascotas", true).esValido());
    }

    @Test
    void booleanoFalseCuentaComoValor() {
        AtributoBooleano a = new AtributoBooleano("PoliticaMascotas", true, false);
        assertTrue(a.esValido());
        assertEquals(false, a.getValor());
    }

    @Test
    void booleanoAsignarPosteriorLoHaceValido() {
        AtributoBooleano a = new AtributoBooleano("PoliticaMascotas", true);
        a.asignar(true);
        assertTrue(a.esValido());
        assertEquals(true, a.getValor());
    }

    @Test
    void booleanoOpcionalSinValorEsValido() {
        assertTrue(new AtributoBooleano("PoliticaMascotas", false).esValido());
    }

    // ---------- Tests de AtributoFecha ----------

    @Test
    void fechaObligatoriaSinValorEsInvalida() {
        assertFalse(new AtributoFecha("checkIn", true).esValido());
    }

    @Test
    void fechaObligatoriaConValorEsValida() {
        LocalDate fecha = LocalDate.of(2026, 12, 1);
        AtributoFecha a = new AtributoFecha("checkIn", true, fecha);
        assertTrue(a.esValido());
        assertEquals(fecha, a.getValor());
    }

    @Test
    void fechaAsignarPosteriorLaHaceValida() {
        AtributoFecha a = new AtributoFecha("checkIn", true);
        a.asignar(LocalDate.of(2026, 12, 5));
        assertTrue(a.esValido());
        assertEquals(LocalDate.of(2026, 12, 5), a.getValor());
    }

    @Test
    void fechaOpcionalSinValorEsValida() {
        assertTrue(new AtributoFecha("checkOut", false).esValido());
    }

    // ---------- ServicioIndividual ----------

    @Test
    void sinDescuentoPrecioFinalEsIgualAlBase() {
        assertEquals(15000, hotel.getPrecioBase(), 0.001);
        assertEquals(15000, hotel.getPrecioFinal(), 0.001);
    }

    @Test
    void servicioSinAtributosEsValido() {
        assertTrue(hotel.esValido());
    }

    @Test
    void servicioConAtributoObligatorioSinValorEsInvalido() {
        hotel.agregarAtributo(new AtributoNumerico("CapacidadMaxima", true));
        assertFalse(hotel.esValido());
    }

    @Test
    void servicioConAtributosCorrectosEsValido() {
        hotel.agregarAtributo(new AtributoNumerico("CapacidadMaxima", true, 40.0));
        hotel.agregarAtributo(new AtributoBooleano("PoliticaMascotas", false));
        assertTrue(hotel.esValido());
    }

    @Test
    void servicioSeVuelveValidoAlAsignarElValorAlAtributo() {
        AtributoNumerico capacidad = new AtributoNumerico("CapacidadMaxima", true);
        hotel.agregarAtributo(capacidad);
        assertFalse(hotel.esValido());

        capacidad.asignar(40.0);
        assertTrue(hotel.esValido());
    }

    @Test
    void noSePuedeAgregarUnAtributoDuplicado() {
        hotel.agregarAtributo(new AtributoTexto("email", true, "a@b.com"));
        assertThrows(IllegalArgumentException.class,
                () -> hotel.agregarAtributo(new AtributoTexto("email", false)));
    }
}