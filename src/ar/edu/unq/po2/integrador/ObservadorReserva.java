package ar.edu.unq.po2.integrador;

public interface ObservadorReserva {
	void actualizarEstado(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo);
}