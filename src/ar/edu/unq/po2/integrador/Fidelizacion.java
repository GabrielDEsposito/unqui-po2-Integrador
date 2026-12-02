package ar.edu.unq.po2.integrador;


public class Fidelizacion implements ObservadorReserva{
	@Override
	public void actualizarEstado(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo) {
		if (nuevo.requiereFidelizacion()) {
			System.out.println("[Club Viajeros] ¡Hola! Lamentamos la cancelación. " + "Te enviamos un cupón del 5% de descuento para tu próximo viaje.");
		}
	}
}
