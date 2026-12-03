package ar.edu.unq.po2.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ar.edu.unq.po2.integrador.Cupo;
import ar.edu.unq.po2.integrador.CupoInsuficienteException;

public class CupoTest {
    @Test
    void cupoNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Cupo(-1, null, null));
    }

    @Test
    void reservarDisminuyeLosDisponibles() {
        Cupo c = new Cupo(5, null, null);
        c.reservar(2);

        assertEquals(3, c.disponibles());
        assertEquals(2, c.getReservados());
        assertEquals(5, c.getTotal());
        assertTrue(c.hayDisponible());
    }

    @Test
    void reservarTodoDejaSinDisponibilidad() {
        Cupo c = new Cupo(2, null, null);
        c.reservar(2);
        assertFalse(c.hayDisponible());
    }

    @Test
    void reservarDeMasLanzaExcepcion() {
        Cupo c = new Cupo(2, null, null);
        assertThrows(CupoInsuficienteException.class, () -> c.reservar(3));
    }

    @Test
    void liberarAumentaLosDisponibles() {
        Cupo c = new Cupo(5, null, null);
        c.reservar(3);
        c.liberar(2);
        assertEquals(1, c.getReservados());
    }

    @Test
    void liberarDeMasNoDejaReservadosNegativos() {
        Cupo c = new Cupo(5, null, null);
        c.reservar(1);
        c.liberar(10);
        assertEquals(0, c.getReservados());
    }
    
    @Test
    void setTotalActualizaElTotalYLosDisponibles() {
        Cupo c = new Cupo(5, null, null);
        c.reservar(2);

        c.setTotal(10);

        assertEquals(10, c.getTotal());
        assertEquals(10, c.getTotal());
        assertEquals(8, c.disponibles());
    }

    @Test
    void incluyeConFechaNullDevuelveFalse() {
        Cupo c = new Cupo(5, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 20));
        assertFalse(c.incluye(null));
    }

    @Test
    void incluyeSinLimitesAceptaCualquierFecha() {
        Cupo c = new Cupo(5, null, null);
        assertTrue(c.incluye(LocalDate.of(2026, 5, 5)));
    }

    @Test
    void incluyeFechaDentroDelRangoYEnLosExtremos() {
        Cupo c = new Cupo(5, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 20));

        assertTrue(c.incluye(LocalDate.of(2026, 1, 15)));
        assertTrue(c.incluye(LocalDate.of(2026, 1, 10)));
        assertTrue(c.incluye(LocalDate.of(2026, 1, 20)));
    }

    @Test
    void incluyeFechaFueraDelRangoDevuelveFalse() {
        Cupo c = new Cupo(5, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 20));

        assertFalse(c.incluye(LocalDate.of(2026, 1, 9)));
        assertFalse(c.incluye(LocalDate.of(2026, 1, 21)));
    }
}
