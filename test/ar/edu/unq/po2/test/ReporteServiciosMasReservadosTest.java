package ar.edu.unq.po2.test;

import ar.edu.unq.po2.integrador.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class ReporteServiciosMasReservadosTest {

	private final Cupo periodo = new Cupo(0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

    @Test
    void aceptarSeIdentificaAnteElVisitorYDevuelveSuResultado() {
        VisitorReporte visitor = mock(VisitorReporte.class);
        ReporteServiciosMasReservados reporte =
            new ReporteServiciosMasReservados(periodo, List.of());
        when(visitor.visitar(reporte)).thenReturn("resultado");

        assertEquals("resultado", reporte.aceptar(visitor));
        verify(visitor).visitar(reporte);
    }

    @Test
    void ordenaLasFilasPorUnidadesVendidasDeMayorAMenor() {
        FilaServicioReservado pocas = mock(FilaServicioReservado.class);
        FilaServicioReservado muchas = mock(FilaServicioReservado.class);
        when(pocas.getUnidadesVendidas()).thenReturn(1);
        when(muchas.getUnidadesVendidas()).thenReturn(5);

        ReporteServiciosMasReservados reporte =
            new ReporteServiciosMasReservados(periodo, List.of(pocas, muchas));

        assertSame(muchas, reporte.getFilas().get(0));
        assertSame(pocas, reporte.getFilas().get(1));
    }

    @Test
    void getDesdeYGetHastaDevuelvenLasFechasDelPeriodo() {
        ReporteServiciosMasReservados reporte =
            new ReporteServiciosMasReservados(periodo, List.of());

        assertEquals(LocalDate.of(2026, 1, 1), reporte.getDesde());
        assertEquals(LocalDate.of(2026, 12, 31), reporte.getHasta());
    }
}