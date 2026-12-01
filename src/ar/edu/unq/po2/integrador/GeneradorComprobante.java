package ar.edu.unq.po2.integrador;




public class GeneradorComprobante implements ObservadorReserva{
	//private static final Set<TipoEstado> estadosQueNotifican = EnumSet.of(TipoEstado.FINALIZADA);
	
	@Override
	public void reservaFinalizada(Reserva reserva) {
		reserva.registrarVoucher(new Voucher(reserva.costoServicio()));
	}
	
	//private void crearComprobanteFiscalYVoucher(Reserva reserva) {
		//reserva.registrarVoucher(new Voucher(reserva.costoServicio()));
	//}
}
