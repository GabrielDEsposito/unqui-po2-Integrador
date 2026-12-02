package ar.edu.unq.po2.integrador;


public class GeneradorComprobante implements ObservadorReserva{
	
	@Override
	public void actualizarEstado(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo) {
		if (nuevo.requiereComprobante()) {
			reserva.registrarVoucher(new Voucher(reserva.costoServicio()));
		}
	}
}
