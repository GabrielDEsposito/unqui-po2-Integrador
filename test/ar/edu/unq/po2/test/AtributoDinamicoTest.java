package ar.edu.unq.po2.test;

import ar.edu.unq.po2.integrador.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AtributoDinamicoTest {

    private Cupo cupo;
    private ServicioIndividual hotel;
    private AtributoDinamico obligatorio;
    private AtributoDinamico opcional;

    @BeforeEach
    void setUp() {
        cupo = mock(Cupo.class);
        hotel = new ServicioIndividual(1, "Noche de Hotel Central", "Hotel 4 estrellas",
                "Hoteles SA", Categoria.ALOJAMIENTO, 15000, 0, cupo);

        obligatorio = new AtributoDinamico("email", true, TipoAtributo.TEXTO);
        opcional = new AtributoDinamico("apodo", false, TipoAtributo.TEXTO);
    }

    @Test
    void sinDescuentoPrecioFinalEsIgualAlBase() {
        assertEquals(15000, hotel.getPrecioBase(), 0.001);
        assertEquals(15000, hotel.getPrecioFinal(), 0.001);
    }

    @Test
    void servicioConAtributoObligatorioSinValorEsInvalido() {
        hotel.agregarAtributo(new AtributoDinamico("CapacidadMaxima", true, TipoAtributo.NUMERICO));
        assertFalse(hotel.esValido());
    }

    @Test
    void servicioConAtributosCorrectosEsValido() {
        hotel.agregarAtributo(new AtributoDinamico("CapacidadMaxima", true, "numerico"));
        hotel.agregarAtributo(new AtributoDinamico("PoliticaMascotas", false, "booleano"));
        hotel.asignarValor("CapacidadMaxima", "40");
        assertTrue(hotel.esValido());
    }

    @Test
    void servicioConValorDelTipoIncorrectoEsInvalido() {
        hotel.agregarAtributo(new AtributoDinamico("CapacidadMaxima", true, TipoAtributo.NUMERICO));
        hotel.asignarValor("CapacidadMaxima", "muchas");
        assertFalse(hotel.esValido());
    }

    @Test
    void atributoObligatorioSinValorNoValida() {
        assertFalse(obligatorio.validarValor(null));
        assertFalse(obligatorio.validarValor("   "));
    }

    @Test
    void atributoOpcionalSinValorValida() {
        assertTrue(opcional.validarValor(null));
        assertTrue(opcional.validarValor(""));
    }

    @Test
    void elAtributoDelegaLaConsistenciaEnSuTipo() {
        AtributoDinamico fecha = new AtributoDinamico("checkIn", true, TipoAtributo.FECHA);

        assertTrue(fecha.validarValor("2026-12-01"));
        assertFalse(fecha.validarValor("01/12/2026"));
    }

    @Test
    void elTipoComoTextoSeResuelveSinImportarMayusculasNiEspacios() {
        AtributoDinamico numerico = new AtributoDinamico("rating", true, "  Numerico ");

        assertTrue(numerico.validarValor("4.5"));
        assertFalse(numerico.validarValor("cuatro"));
    }

    @Test
    void unTipoInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new AtributoDinamico("color", true, "color"));
    }
}