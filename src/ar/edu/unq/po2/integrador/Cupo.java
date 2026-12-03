package ar.edu.unq.po2.integrador;

import java.time.LocalDate;

public class Cupo {
	private int total;
	private int reservados;
	private LocalDate desde;
	private LocalDate hasta;
	
	public Cupo(int total, LocalDate desde, LocalDate hasta) {
	    if (total < 0) throw new IllegalArgumentException("El cupo no puede ser negativo");
	    this.total = total;
	    this.desde = desde;
	    this.hasta = hasta;
	}
	
	public boolean hayDisponible() {
		return reservados < total;
	}
	
	public int disponibles() {
		return total - reservados;
	}
	
	public int getTotal() {
		return total;
	}
	
	public void setTotal(int total) {
		this.total = total;
	}
	
	public int getReservados() {
		return reservados;
	}
	
	public int setReservados(int reservados) {
		return this.reservados = reservados;
	}
	
	
	public void reservar(int unidades) {
        if (unidades > disponibles()) throw new CupoInsuficienteException("Se piden " + unidades + " unidades y solo hay " + disponibles());
        reservados += unidades;
    }

    public void liberar(int unidades) {
        reservados = Math.max(0, reservados - unidades);
    }

	public LocalDate getDesde() { return desde; }
	public LocalDate getHasta() { return hasta; }

	public boolean incluye(LocalDate fecha) {
	    return fecha != null
	        && (desde == null || !fecha.isBefore(desde))
	        && (hasta == null || !fecha.isAfter(hasta));
	}
}
