package ar.edu.unq.po2.integrador;

public interface ObservadorReserva {
	default void reservaConfirmada(Reserva reserva) {}
	default void reservaEnCurso(Reserva reserva) {}
	default void reservaFinalizada(Reserva reserva) {}
	default void reservaCancelada(Reserva reserva) {}
}