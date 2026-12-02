package ar.edu.unq.po2.integrador;



public class Fidelizacion implements ObservadorReserva{
	//private static final Set<TipoEstado> estadosQueNotifican = EnumSet.of(TipoEstado.CANCELADA);
	
	@Override
	public void reservaCancelada(Reserva reserva) {
		System.out.println("[Club Viajeros] ¡Hola! Lamentamos la cancelación. Te enviamos un cupón del 5% de descuento para tu próximo viaje.");
	}
	
	//private void enviarMensajeCuponDescuento(Reserva reserva) {
      //  System.out.println("[Club Viajeros] ¡Hola! Lamentamos la cancelación. Te enviamos un cupón del 5% de descuento para tu próximo viaje.");		
	//}
}
