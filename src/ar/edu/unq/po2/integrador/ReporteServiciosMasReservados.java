package ar.edu.unq.po2.integrador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReporteServiciosMasReservados implements Reporte {
    private final List<FilaServicioReservado> filas;
    private final Cupo periodo;
    private final List<RegistroVenta> registros = new ArrayList<>();

   public ReporteServiciosMasReservados(Cupo periodo, List<FilaServicioReservado> filas) {
	this.periodo = periodo;
	this.filas = filas.stream()
		.sorted(Comparator.comparingInt(FilaServicioReservado::getUnidadesVendidas).reversed())
		.toList();
    }

    public LocalDate getDesde() { 
        return periodo.getDesde(); 
    }
    
    public LocalDate getHasta() { 
        return periodo.getHasta(); 
    }

    public List<FilaServicioReservado> getFilas() { 
        return filas; 
    }

    @Override
    public String aceptar(VisitorReporte visitor) { 
        return visitor.visitar(this);  
    }
}